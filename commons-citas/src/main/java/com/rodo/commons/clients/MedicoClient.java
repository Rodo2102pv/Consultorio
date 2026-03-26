package com.rodo.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.rodo.commons.configuration.FeignClientConfig;
import com.rodo.commons.dto.MedicoResponse;
import com.rodo.commons.dto.PacienteResponse;

@FeignClient(name = "medicos-msv", configuration = FeignClientConfig.class)
public interface MedicoClient {
	
	@GetMapping("/{id:[0-9]+}")
	MedicoResponse obtenerMedicoPorId(@PathVariable Long id);

	
	@GetMapping("/id-medico/{id:[0-9]+}")
	MedicoResponse obtenerMedicoPorIdSinEstado(@PathVariable("id") Long id);


		@PutMapping("/{idMedico}/disponibilidad/{idDisponibilidad}")
		void actualizarDisponibilidad(
		    @PathVariable("idMedico") Long idMedico, 
		    @PathVariable("idDisponibilidad") Long idDisponibilidad);


}
