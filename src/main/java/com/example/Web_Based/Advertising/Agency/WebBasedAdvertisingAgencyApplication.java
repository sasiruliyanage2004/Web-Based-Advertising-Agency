package com.example.Web_Based.Advertising.Agency;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class WebBasedAdvertisingAgencyApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebBasedAdvertisingAgencyApplication.class, args);
	}

}
