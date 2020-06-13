package pt.unl.fct.di.apdc.geotrails.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Page;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@Configuration
@EnableSwagger2
public class SwaggerConfig {
	
	@Bean
	public Docket api() {
		return new Docket(DocumentationType.SWAGGER_2)
				.useDefaultResponseMessages(false)
				.ignoredParameterTypes(new Class[] {Page.class})
				.select()
				.apis(RequestHandlerSelectors.basePackage("pt.unl.fct.di.apdc.geotrails"))
				.paths(PathSelectors.ant("/rest/**"))
				.build().apiInfo(info());
	}

	private ApiInfo info() {
		return new ApiInfoBuilder().title("Geotrails Rest Api")
				.description("Geotrails Rest requests details.")
				.contact(new Contact("Geotrails", "", "g.condeco@campus.fct.unl.pt"))
				.license("Apache 2.0")
                .licenseUrl("http://www.apache.org/licenses/LICENSE-2.0.html")
                .version("1.0.0")
                .build();
	}
}