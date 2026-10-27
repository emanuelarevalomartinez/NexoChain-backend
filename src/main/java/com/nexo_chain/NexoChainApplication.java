package com.nexo_chain;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class NexoChainApplication {

	public static void main(String[] args) {
		SpringApplication.run(NexoChainApplication.class, args);
	}

}
