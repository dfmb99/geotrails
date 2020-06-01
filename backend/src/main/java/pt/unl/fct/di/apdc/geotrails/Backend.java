package pt.unl.fct.di.apdc.geotrails;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import com.google.appengine.repackaged.com.google.api.client.util.Lists;

import pt.unl.fct.di.apdc.geotrails.daos.UserDAO;
import pt.unl.fct.di.apdc.geotrails.repositories.UserRepository;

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
	
	/*@Component
	class CMD implements CommandLineRunner {
		
		@Autowired
		UserRepository repo;

		@Override
		public void run(String... args) throws Exception {
			List<UserDAO> users = Lists.newArrayList(repo.findAll());
			for(UserDAO u : users)
				u.getUuids().clear();
			repo.saveAll(users);
			System.exit(0);
		}	
		
	}*/
}