package pt.unl.fct.di.apdc.geotrails;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import pt.unl.fct.di.apdc.geotrails.daos.CommentDAO;
import pt.unl.fct.di.apdc.geotrails.repositories.CommentRepository;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage;
import pt.unl.fct.di.apdc.geotrails.utils.CloudStorage.CloudStorageFolder;
import pt.unl.fct.di.apdc.geotrails.utils.Constants;

@SpringBootApplication(exclude = { JacksonAutoConfiguration.class })
@EnableScheduling
public class Backend {

	public static void main(String[] args) {
		SpringApplication.run(Backend.class, args);
	}

	public static class ServletInitializer extends SpringBootServletInitializer {
		@Override
		protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
			return application.sources(Backend.class);
		}
	}

	@Component
	static class CMD implements CommandLineRunner {

		@Autowired
		Gson g;
		
		@Autowired
		CommentRepository repo;
		
		@Override
		public void run(String... args) throws Exception {
			byte[] bytes = CloudStorage.getPrivate("properties.json", CloudStorageFolder.SYSTEM);
			Map<String, Map<String, String>> data = g.fromJson(new String(bytes, StandardCharsets.UTF_8),
					new TypeToken<Map<String, Map<String, String>>>() {
					}.getType());
			Constants.setData(data);
			List<CommentDAO> daos = Lists.newArrayList(repo.findAll());
			daos.forEach(c -> c.setGroup(null));
			repo.saveAll(daos);
		}
	}
}