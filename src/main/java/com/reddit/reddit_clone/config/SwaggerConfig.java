package com.reddit.reddit_clone.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class SwaggerConfig implements WebMvcConfigurer {
	@Bean
	public OpenAPI expenseApi() {
		return new OpenAPI()
			.info(new Info().title("Reddit clone Api")
				.description("API for Reddit clone Application")
				.version("v0.0.1")
				.license(new License().name("Apache License Version 2.0")))
			.externalDocs(new ExternalDocumentation()
				.description("Expense Tracker Wiki Documentation")
				.url("https://expensetracker.wiki/docs"));
	}
}