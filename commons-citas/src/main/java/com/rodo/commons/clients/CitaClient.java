package com.rodo.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.rodo.commons.configuration.FeignClientConfig;

@FeignClient(name = "citas-msv", configuration = FeignClientConfig.class)
public interface CitaClient {

	@GetMapping("/paciente/{idPaciente}/tiene-citas-activas")
	Boolean pacienteTieneCitasActivas(@PathVariable("idPaciente") Long idPaciente);

	@GetMapping("/medico/{idMedico}/tiene-citas-activas")
	Boolean medicoTieneCitasActivas(@PathVariable("idMedico") Long idMedico);
}