package pt.unl.fct.di.apdc.geotrails;

import java.util.ArrayList;
import java.util.Arrays;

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

import pt.unl.fct.di.apdc.geotrails.daos.LatLng;
import pt.unl.fct.di.apdc.geotrails.daos.PathDAO;
import pt.unl.fct.di.apdc.geotrails.repositories.PathRepository;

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

	/*@Component
	class CMD implements CommandLineRunner {

		Logger l = LoggerFactory.getLogger(CMD.class);

		@Autowired
		PathRepository repo;

		@Override
		public void run(String... args) throws Exception {
			repo.saveAll(Arrays.asList(
					new PathDAO(null, "Daniel Batista", "Traul do Daniel", "Descrição do trail", 18.1, 1,
							Arrays.asList("topico 1", "topico 2"), Arrays.asList(new LatLng(-8.1, 38.2)),
							new ArrayList<>(), new ArrayList<>()),
					new PathDAO(null, "José Oliveira", "Traul do Zé", "Descrição do trail de zelda e smash", 18.1, 1,
							Arrays.asList("topico 3", "topico 4"), Arrays.asList(new LatLng(-9.1, 37.2)),
							new ArrayList<>(), new ArrayList<>()),
					new PathDAO(null, "Daniel Batista", "Traul do Daniel2", "Descrição do trail",
							18.1, 1, Arrays.asList("topico 1", "topico 2"), Arrays.asList(new LatLng(-8.1, 38.2)),
							new ArrayList<>(), new ArrayList<>()),
					new PathDAO(null, "Gonçalo Condeço", "Trail do Gonçalo", "Descrição do trail",
							18.1, 1, Arrays.asList("topico 1", "topico 2"), Arrays.asList(new LatLng(-8.1, 38.2)),
							new ArrayList<>(), new ArrayList<>()),
					new PathDAO(null, "Matilde Lucas", "Traul da Matilde", "Descrição do trail",
							18.1, 1, Arrays.asList("topico 1", "topico 2"), Arrays.asList(new LatLng(-8.1, 38.2)),
							new ArrayList<>(), new ArrayList<>()),
					new PathDAO(null, "Guilherme Ribeiro", "Trail do Guilherme", "Descrição do trail",
							18.1, 1, Arrays.asList("topico 1", "topico 2"), Arrays.asList(new LatLng(-8.1, 38.2)),
							new ArrayList<>(), new ArrayList<>()),
					new PathDAO(null, "Guilherme Ribeiro", "Trail do Guilherme", "Descrição do trail",
							18.1, 1, Arrays.asList("topico 1", "topico 2"), Arrays.asList(new LatLng(-8.1, 38.2)),
							new ArrayList<>(), new ArrayList<>())));
			System.exit(0);
		}

	}*/
}