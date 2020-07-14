package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static java.util.Optional.of;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.LANG;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.BACK_OFFICE;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.END_USER;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.PREMIUM;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.ROOT;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.ENTITIES;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Future;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.appengine.api.datastore.DatastoreService;
import com.google.appengine.api.datastore.DatastoreServiceFactory;
import com.google.appengine.api.datastore.Entity;
import com.google.appengine.api.datastore.Query;
import com.google.appengine.api.datastore.Query.FilterOperator;
import com.google.appengine.repackaged.com.google.api.client.util.Lists;
import com.google.cloud.monitoring.v3.MetricServiceClient;
import com.google.cloud.monitoring.v3.MetricServiceClient.ListTimeSeriesPagedResponse;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.monitoring.v3.Aggregation;
import com.google.monitoring.v3.ListTimeSeriesRequest;
import com.google.monitoring.v3.ProjectName;
import com.google.monitoring.v3.TimeInterval;
import com.google.protobuf.Duration;
import com.google.protobuf.util.Timestamps;

import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.daos.SentimentAnalysisDAO;
import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.dtos.GCPMetricsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.StatsDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.FailedDependency424Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServer500Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptable406Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.LogRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.SentimentAnalysisRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.Constants.Stats;
import pt.unl.fct.di.apdc.geotrails.utils.Notifications;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Service
@Slf4j
public class SystemService {

	@Autowired
	private LogRepository logs;

	@Autowired
	private UserRepository users;

	@Autowired
	private PathRepository paths;

	@Autowired
	private SentimentAnalysisRepository sentiments;

	@Autowired
	private Gson g;

	private DatastoreService datastore = DatastoreServiceFactory.getDatastoreService();

	@Async
	public Future<Page<LogDAO>> findLogs(String by, String value, Integer page, Integer size, String order,
			String orderDir) {
		Pageable pageable = Utils.logsPage(page, by, size, order, orderDir);
		switch (by) {
		case "key":
			return new AsyncResult<Page<LogDAO>>(logs.findAll(pageable));
		case "username":
			return new AsyncResult<Page<LogDAO>>(logs.findByUsername(value, pageable));
		}
		return null;
	}

	public Object metrics(Long start, String filter, Long merge) {
		Stats stats = Stats.parse(filter);
		if (stats.filter().equalsIgnoreCase("datastore")) {
			List<Object> result = new LinkedList<>();
			ENTITIES.forEach(e -> {
				Query q = new Query("__Stat_Kind__")
						.setFilter(new Query.FilterPredicate("kind_name", FilterOperator.EQUAL, e));
				Entity ent = datastore.prepare(q).asSingleEntity();
				if (ent != null)
					result.add(clean(ent));
			});
			result.add(clean(datastore.prepare(new Query("__Stat_Total__")).asSingleEntity()));
			return result;
		}
		try (MetricServiceClient client = MetricServiceClient.create()) {
			ProjectName name = ProjectName.of("geotrails");
			TimeInterval interval = TimeInterval.newBuilder()
					.setStartTime(Timestamps.fromMillis(start == 0 ? System.currentTimeMillis() - 1800000 : start))
					.setEndTime(Timestamps.fromMillis(System.currentTimeMillis())).build();
			ListTimeSeriesRequest request;
			if (merge < 10)
				request = ListTimeSeriesRequest.newBuilder().setName(name.toString()).setFilter(stats.filter())
						.setInterval(interval).build();
			else {
				Aggregation aggregation = Aggregation.newBuilder()
						.setAlignmentPeriod(Duration.newBuilder().setSeconds(merge).build())
						.setPerSeriesAligner(Aggregation.Aligner.ALIGN_MEAN).build();
				request = ListTimeSeriesRequest.newBuilder().setAggregation(aggregation).setName(name.toString())
						.setFilter(stats.filter()).setInterval(interval).build();
			}
			ListTimeSeriesPagedResponse response = client.listTimeSeries(request);
			return new GCPMetricsDTO(Lists.newArrayList(response.iterateAll()));
		} catch (IOException e) {
			throw new InternalServer500Exception("");
		}
	}

	public StatsDTO simpleStats() {
		return new StatsDTO(users.countByRole(END_USER), users.countByRole(PREMIUM), users.countByRole(BACK_OFFICE),
				users.countByRole(ROOT), paths.countByDiff(0), paths.countByDiff(1), paths.countByDiff(2),
				paths.countByDiff(3));
	}

	@Async
	public Future<String> oldLogs(HttpServletRequest request) {
		String lang = request.getHeader(LANG);
		if (lang == null)
			throw new NotAcceptable406Exception(noHeader(LANG));
		return new AsyncResult<String>(
				String.format("https://storage.cloud.google.com/geotrails.appspot.com/system/staging/Logs%s.pdf",
						lang.toLowerCase()));
	}

	@SuppressWarnings("serial")
	public Optional<Map<String, Map<String, Object>>> getProperties() {
		return of(g.fromJson(new String(CloudStorage.getPrivate("properties.json", CloudStorageFolder.SYSTEM),
				StandardCharsets.UTF_8), new TypeToken<Map<String, Map<String, String>>>() {
				}.getType()));
	}

	@SuppressWarnings("serial")
	public Optional<Void> setProperties(Map<String, Map<String, Object>> map) {
		try {
			CloudStorage.uploadPrivate("properties.json", CloudStorageFolder.SYSTEM, null,
					g.toJson(map, new TypeToken<Map<String, Map<String, String>>>() {
					}.getType()).getBytes("UTF8"));
		} catch (UnsupportedEncodingException e) {
			log.error("encoding", e);
			throw new InternalServer500Exception("");
		}
		return empty();
	}

	@Async
	public Future<Page<SentimentAnalysisDAO>> sentiments(String username, Integer page, Integer size) {
		return new AsyncResult<Page<SentimentAnalysisDAO>>(
				sentiments.findAllByOwner(username, PageRequest.of(page, size)));
	}

	@Transactional
	@SuppressWarnings("serial")
	public Optional<Void> warn(String username, String cause, String decision, boolean banned, HttpServletRequest request) {
		Optional<UserDAO> user = users.findById(username);
		String lang = request.getHeader(LANG);
		if (lang == null)
			throw new NotAcceptable406Exception(noHeader(LANG));
		if (!user.isPresent())
			throw new FailedDependency424Exception("");
		UserDAO u = user.get();
		List<SentimentAnalysisDAO> it = Lists.newArrayList(sentiments.findAllByOwner(username));
		Notifications.warnEmail(u.getEmail(), username, lang, g.toJson(it, new TypeToken<List<SentimentAnalysisDAO>>() {
		}.getType()), cause, decision);
		if(banned) {
			u.setBanned(banned);
			users.save(u);
		}
		return empty();
	}

	private static Map<String, Object> clean(Entity entity) {
		Map<String, Object> result = entity.getProperties();
		Map<String, Object> prop = new HashMap<>();
		String name = (String) result.get("kind_name");
		prop.put("kind", name == null ? "global" : name);
		prop.put("indexes", result.get("builtin_index_bytes"));
		prop.put("indexBytes", result.get("builtin_index_count"));
		prop.put("compositeIndexes", result.get("composite_index_count"));
		prop.put("compositeBytes", result.get("composite_index_bytes"));
		prop.put("bytes", result.get("bytes"));
		prop.put("entityBytes", result.get("entity_byters"));
		prop.put("count", result.get("count"));
		return prop;
	}
}