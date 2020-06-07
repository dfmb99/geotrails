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
		UserRepository repo;

		@Override
		public void run(String... args) throws Exception {
			repo.save(new UserDAO("Gonçalo Condeço", "goncalo.acondeco@gmail.com", "Gonçalo Condeço", null, null,
					DigestUtils.sha512Hex("1234"), null, null, null, null, null, Long.toString(System.currentTimeMillis()),
					Long.toString(System.currentTimeMillis()), null, 4, new HashSet<>(), new HashSet<>(), true, false));
		}

	}*/
}