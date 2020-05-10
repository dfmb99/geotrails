package pt.unl.fct.di.apdc.geotrails.services;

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
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.configuration.BeanUtils;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.repositories.LogRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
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