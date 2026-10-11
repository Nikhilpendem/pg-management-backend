package com.pgmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableScheduling
public class PgmanagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(PgmanagementApplication.class, args);
	}

}
