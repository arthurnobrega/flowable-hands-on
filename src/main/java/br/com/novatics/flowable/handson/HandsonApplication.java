package br.com.novatics.flowable.handson;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.flowable.spring.boot.eventregistry.EventRegistryAutoConfiguration;

@SpringBootApplication(exclude = {EventRegistryAutoConfiguration.class})
public class HandsonApplication {

	public static void main(String[] args) {
		SpringApplication.run(HandsonApplication.class, args);
	}

}
