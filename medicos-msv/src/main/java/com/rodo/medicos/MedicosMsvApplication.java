package com.rodo.medicos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.rodo.medicos", "com.rodo.commons"})
public class MedicosMsvApplication {

	public static void main(String[] args) {
		SpringApplication.run(MedicosMsvApplication.class, args);
	}

}
