package pt.unl.fct.di.apdc.geotrails;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.google.appengine.api.datastore.DatastoreService;
import com.google.appengine.api.datastore.DatastoreServiceFactory;
import com.google.appengine.api.datastore.Entity;
import com.google.appengine.api.datastore.Query;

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
	
	@Controller
	public class ErrorControllerClass implements ErrorController {

		@RequestMapping("/error")
		public String index() {
			return "index.html";
		}

		@Override
		public String getErrorPath() {
			return "index.html";
		}
	}
	
	/**@Component
	class CMD implements CommandLineRunner {

		Logger l = LoggerFactory.getLogger(CMD.class);
		
		@Autowired
		UserRepository repo;
		
		@Override
		public void run(String... args) throws Exception {
			repo.findById()
		}
		
	}*/
}