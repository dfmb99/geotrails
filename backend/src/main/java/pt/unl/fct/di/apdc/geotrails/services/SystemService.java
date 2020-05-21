package pt.unl.fct.di.apdc.geotrails.services;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.Future;
import org.eclipse.collections.impl.map.mutable.UnifiedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import com.google.cloud.monitoring.v3.MetricServiceClient;
import com.google.cloud.monitoring.v3.MetricServiceClient.ListTimeSeriesPagedResponse;
import com.google.gson.Gson;
import com.google.monitoring.v3.ListTimeSeriesRequest;
import com.google.monitoring.v3.ProjectName;
import com.google.monitoring.v3.TimeInterval;
import com.google.protobuf.util.Timestamps;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.configuration.BeanUtils;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServerException;
import pt.unl.fct.di.apdc.geotrails.repositories.LogRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.Constants.Stats;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Service
@Slf4j
public class SystemService {

	@Autowired
	private LogRepository logs;

	@Async
	public Future<Page<LogDAO>> findLogs(String by, String value, Integer page, Integer size, String order) {
		Pageable pageable = Utils.logsPage(page, by, size, order);
		switch (by) {
		case "key":
			return new AsyncResult<Page<LogDAO>>(logs.findAll(pageable));
		case "username":
			return new AsyncResult<Page<LogDAO>>(logs.findByUsername(value, pageable));
		}
		return null;
	}

	/**
	 * Geo queries https://github.com/kungfoo/geohash-java/issues/29
	 * 
	 * 
	 * https://github.com/GoogleCloudPlatform/java-docs-samples/tree/master/monitoring
	 * https://cloud.google.com/monitoring/custom-metrics/creating-metrics
	 * https://cloud.google.com/monitoring/custom-metrics/reading-metrics
	 * https://cloud.google.com/monitoring/custom-metrics/browsing-metrics
	 * https://cloud.google.com/monitoring/api/metrics_gcp#gcp-appengine
	 */

	public Object metrics(long start, String filter) {
		try (MetricServiceClient client = MetricServiceClient.create()) {
			ProjectName name = ProjectName.of("geotrails");
			TimeInterval interval = TimeInterval.newBuilder()
					.setStartTime(Timestamps.fromMillis(start))
					.setEndTime(Timestamps.fromMillis(System.currentTimeMillis()))
					.build();
			ListTimeSeriesRequest request = ListTimeSeriesRequest.newBuilder()
					.setName(name.toString())
					.setFilter(Stats.parse(filter).filter())
					.setInterval(interval)
					.build();
			ListTimeSeriesPagedResponse response = client.listTimeSeries(request);
			return response.iterateAll();
		} catch (IOException e) {
			throw new InternalServerException("");
		}
	}

	@SuppressWarnings("unchecked")
	// @Scheduled(cron = "0 * * ? * *")
	public void systemOverhaul() {
		log.info("Starting daily system overhaul.");
		String properties = new String(CloudStorage.getPrivate("properties.json", CloudStorageFolder.SYSTEM),
				StandardCharsets.UTF_8);
		Gson g = BeanUtils.getBean(Gson.class);
		Map<String, Object> props = g.fromJson(properties, UnifiedMap.class);
		if ((boolean) props.get("update")) {
			Utils.DURATION = (int) props.get("expiration");
		}
	}
}