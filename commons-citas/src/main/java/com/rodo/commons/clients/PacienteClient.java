package com.rodo.commons.clients;

import java.util.Optional;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.rodo.commons.configuration.FeignClientConfig;
import com.rodo.commons.dto.PacienteResponse;

@FeignClient(name = "pacientes-msv", configuration = FeignClientConfig.class)
public interface PacienteClient {
	
	@GetMapping("/{id:[0-9]+}")
	PacienteResponse obtenerPacientePorId(@PathVariable Long id);

	
	@GetMapping("/id-paciente/{id:[0-9]+}")
	PacienteResponse obtenerPacientePorIdSinEstado(@PathVariable Long id);
	
}
