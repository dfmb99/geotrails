package pt.unl.fct.di.apdc.geotrails;

import java.util.ArrayList;
import java.util.Arrays;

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

import com.google.cloud.datastore.LatLng;

import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;
import pt.unl.fct.di.apdc.geotrails.services.PathService;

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
	class Cmd implements CommandLineRunner {

		@Autowired
		PathService repo;

		@Override
		public void run(String... args) throws Exception {
			repo.addPath(
					new PathDAO(null, "Guilherme Ribeiro", "Primeeiro Path", "desc", 8.5, 1,
							Arrays.asList("primeiero path", "test"), Arrays.asList(LatLng.of(38.754246, -9.129606),
									LatLng.of(38.753584, -9.129366), LatLng.of(38.753986, -9.128502)),
							new ArrayList<>()));
		}

	}*/
}