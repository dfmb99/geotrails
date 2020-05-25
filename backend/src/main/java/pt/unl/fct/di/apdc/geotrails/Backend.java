package pt.unl.fct.di.apdc.geotrails;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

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
		
		@Autowired
		QuestionRepository repo;

		@Override
		public void run(String... args) throws Exception {
			repo.saveAll(Arrays.asList(new QuestionDAO(null, 1, "p1", Arrays.asList("r1", "r2")),
					new QuestionDAO(null, 1, "p2", Arrays.asList("r1", "r2")),
					new QuestionDAO(null, 2, "p3", Arrays.asList("r1", "r2")),
					new QuestionDAO(null, 2, "p4", Arrays.asList("r1", "r2")),
					new QuestionDAO(null, 2, "p5", Arrays.asList("r1", "r2")),
					new QuestionDAO(null, 3, "p6", Arrays.asList("r1", "r2")),
					new QuestionDAO(null, 2, "p7", Arrays.asList("r1", "r2"))));
			System.out.println(repo.countByDiff(1));
			System.out.println(repo.countByDiff(2));
			System.out.println(repo.countByDiff(3));
			System.out.println(repo.countByDiff(4));
		}	
		
	}*/
}