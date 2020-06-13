package pt.unl.fct.di.apdc.geotrails.services;

import static java.util.Optional.empty;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;
import pt.unl.fct.di.apdc.geotrails.daos.LogDAO;
import pt.unl.fct.di.apdc.geotrails.repositories.LogRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;

@Service
@Slf4j
public class CronService {

	@Autowired
	private LogRepository logs;

	@Autowired
	private Gson g;

	@SuppressWarnings({ "serial" })
	public Optional<Void> handleLogs() throws UnsupportedEncodingException {
		Type token = new TypeToken<List<LogDAO>>() {}.getType();
		List<LogDAO> oldies = logs.findByLoginInstantLessThan(System.currentTimeMillis() - 2592000000L);
		byte[] data = CloudStorage.getPrivate("logs.json", CloudStorageFolder.SYSTEM);
		List<LogDAO> evenOlder;
		if(data == null)
			evenOlder = new LinkedList<>();
		else
			evenOlder = g.fromJson(new String(data), token);
		log.info(String.format("Added %d to the %d logs file.", oldies.size(), evenOlder.size()));
		evenOlder.addAll(oldies); 
		byte[] bytes = g.toJson(evenOlder, token).getBytes("UTF8");
		CloudStorage.uploadPrivate("logs.json", CloudStorageFolder.SYSTEM, null, bytes);
		logs.deleteAll(oldies);
		return empty();
	}
}