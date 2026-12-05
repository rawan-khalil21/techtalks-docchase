package com.techtalks.docchase;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DocchaseApplication {

	public static void main(String[] args) {
		SpringApplication.run(DocchaseApplication.class, args);
	}

}

