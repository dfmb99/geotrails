package pt.unl.fct.di.apdc.geotrails;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;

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
		PathRepository repo;

		@Override
		public void run(String... args) throws Exception {
			List<PathDAO> users = Lists.newArrayList(repo.findAll());
			for(PathDAO u : users)
				u.setTopics(Arrays.asList("ola", "adeus"));
			repo.saveAll(users);
			System.exit(0);
		}	
		
	}*/
}