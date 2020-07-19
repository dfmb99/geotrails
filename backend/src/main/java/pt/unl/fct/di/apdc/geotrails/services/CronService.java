package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import static pt.unl.fct.di.apdc.geotrails.utils.Constants.Errors.UNKNOWN;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.google.appengine.repackaged.com.google.api.client.util.Lists;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;

import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.exceptions.InternalServer500Exception;
import pt.unl.fct.di.apdc.geotrails.repositories.LogRepository;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;
import pt.unl.fct.di.apdc.geotrails.utils.Utils;

@Service
@Slf4j
@SuppressWarnings({ "serial" })
public class CronService {

	@Autowired
	private LogRepository logs;

	@Autowired
	private PathRepository paths;

	@Autowired
	private Gson g;

	
	public Optional<Void> handleLogs() {
		try {
			Type token = new TypeToken<List<LogDAO>>() {
			}.getType();
			List<LogDAO> oldies = logs.findByLoginInstantLessThan(System.currentTimeMillis() - 604800000L);
			byte[] data = CloudStorage.getPrivate("logs.json", CloudStorageFolder.SYSTEM);
			List<LogDAO> evenOlder;
			if (data == null)
				evenOlder = new LinkedList<>();
			else
				evenOlder = g.fromJson(new String(data), token);
			log.info(String.format("Added %d to the %d logs file, making it %s long.", oldies.size(), evenOlder.size(),
					oldies.size() + evenOlder.size()));
			oldies.forEach(l -> l.setUsername(Utils.encode(l.getUsername())));
			CloudStorage.uploadPrivate("logs.json", CloudStorageFolder.SYSTEM, null,
					g.toJson(evenOlder, token).getBytes("UTF8"));
			Utils.logsPdf(evenOlder, "pt");
			Utils.logsPdf(evenOlder, "en");
			logs.deleteAll(oldies);
		} catch (UnsupportedEncodingException e) {
			log.error("encoding", e);
			throw new InternalServer500Exception(UNKNOWN);
		}
		return empty();
	}
	
	public Optional<Void> dailyPath() {
		Random random = new Random();
		int daily = random.nextInt((int) (paths.count() - 1));
		List<PathDAO> daos = Lists.newArrayList(paths.findAll());
		PathDAO dao = paths.findByIsOfTheDay(true).get();
		dao.setIsOfTheDay(false);
		PathDAO current = daos.get(daily);
		current.setIsOfTheDay(true);
		paths.saveAll(Arrays.asList(dao, current));
		log.info("Selecting path of the day.");
		return empty();
	}

	@Scheduled(cron = "0 0 0 * * ?")
	public void systemOverhaul() {
		log.info("Starting daily system overhaul.");
		String properties = new String(CloudStorage.getPrivate("properties.json", CloudStorageFolder.SYSTEM),
				StandardCharsets.UTF_8);
		Map<String, Map<String, String>> props = g.fromJson(properties,
				new TypeToken<Map<String, Map<String, String>>>() {
				}.getType());
		if (Boolean.valueOf(props.get("properties").get("update")))
			Constants.setData(props);
		log.info("Finished daily system overhaul.");
	}
}