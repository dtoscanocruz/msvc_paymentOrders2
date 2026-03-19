package com.demo.payments;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.r2dbc.repository.config.EnableR2dbcRepositories;

@SpringBootApplication(scanBasePackages = {"inicio", "com.demo.payments"})
@EnableR2dbcRepositories(basePackages = "com.demo.payments.infrastructure.repository")
public class MsvcPaymentOrdersApplication {

	public static void main(String[] args) {
		SpringApplication.run(MsvcPaymentOrdersApplication.class, args);
	}

}