package pt.unl.fct.di.apdc.geotrails.services;

import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Sterotype.ENTITIES;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.noHeader;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Headers.LANG;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Roles.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import javax.servlet.http.HttpServletRequest;

import org.eclipse.collections.impl.map.mutable.UnifiedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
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
import pt.unl.fct.di.apdc.geotrails.dtos.GCPMetricsDTO;
import pt.unl.fct.di.apdc.geotrails.dtos.StatsDTO;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServer500Exception;
import pt.unl.fct.di.apdc.geotrails.exceptions.NotAcceptable406Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.LogRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.Constants.Stats;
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
	private Gson g;

	private DatastoreService datastore = DatastoreServiceFactory.getDatastoreService();

	@Async
	public Future<Page<LogDAO>> findLogs(String by, String value, Integer page, Integer size, String order, String orderDir) {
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
	@SuppressWarnings("serial")
	public Future<String> oldLogs(HttpServletRequest request) {
		String lang = request.getHeader(LANG);
		if (lang == null)
			throw new NotAcceptable406Exception(noHeader(LANG));
		byte[] data = CloudStorage.getPrivate("logs.json", CloudStorageFolder.SYSTEM);
		List<LogDAO> oldLogs = g.fromJson(new String(data, StandardCharsets.UTF_8), new TypeToken<List<LogDAO>>() {}.getType());
		log.info("logs retrieved");
		return new AsyncResult<String>(Utils.logsPdf(oldLogs, lang));
	}

	@SuppressWarnings("unchecked")
	// @Scheduled(cron = "0 * * ? * *")
	public void systemOverhaul() {
		log.info("Starting daily system overhaul.");
		String properties = new String(CloudStorage.getPrivate("properties.json", CloudStorageFolder.SYSTEM),
				StandardCharsets.UTF_8);
		Map<String, Map<String, String>> props = g.fromJson(properties, UnifiedMap.class);
		if (Boolean.valueOf(props.get("properties").get("update"))) 
			Constants.setData(props);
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