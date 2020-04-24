package pt.unl.fct.di.apdc.geotrails;

import java.util.Date;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import lombok.extern.slf4j.Slf4j;

@SpringBootApplication(exclude = { JacksonAutoConfiguration.class })
@EnableScheduling
@Slf4j
public class Backend {

	public static void main(String[] args) {
		SpringApplication.run(Backend.class, args);
	}

	@Scheduled(fixedRate = 5000)
	public void doSchedule() {
		log.info(new Date().toString());
	}
	
	public static class ServletInitializer extends SpringBootServletInitializer {
		@Override
		protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
			return application.sources(Backend.class);
		}
	}
}