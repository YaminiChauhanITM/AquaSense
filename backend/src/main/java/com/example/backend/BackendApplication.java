package com.example.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.example.backend.config.DemoProfileSafety;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@SpringBootApplication
@OpenAPIDefinition(info=@Info(title="AquaSense API",version="1.0",description="Smart Water Quality & Complaint Management API"))
@SecurityScheme(name="bearerAuth",type=SecuritySchemeType.HTTP,bearerFormat="JWT",scheme="bearer")
public class BackendApplication {
	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(BackendApplication.class);
		application.addInitializers(context -> DemoProfileSafety.verify(context.getEnvironment()));
		application.run(args);
	}
}
