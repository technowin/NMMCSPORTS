package com.example.sportsscheme;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class SportsschemeApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext ctx = SpringApplication.run(SportsschemeApplication.class, args);

		Environment env = ctx.getEnvironment();
		String port = env.getProperty("server.port", "8080");
		String contextPath = env.getProperty("server.servlet.context-path", "");
		String url = "http://localhost:" + port + contextPath + "/";

		System.out.println();
		System.out.println("  >>> Open in Chrome: " + url);
		System.out.println();
	}

}