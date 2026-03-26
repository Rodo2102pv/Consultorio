package com.rodo.commons.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.rodo.commons.dto.MedicoResponse;
import com.rodo.commons.dto.PacienteResponse;

@FeignClient(name = "medicos-msv")
public interface MedicoClient {
	
	@GetMapping("/{id:[0-9]+}")
	MedicoResponse obtenerMedicoPorId(@PathVariable Long id);

	
	@GetMapping("/id-medico/{id:[0-9]+}")
	MedicoResponse obtenerMedicoPorIdSinEstado(@PathVariable("id") Long id);
	
	
	/*@PutMapping("/id-medico/{id:[0-9]+}/disponibilidad")
	void actualizarDisponibilidad(@PathVariable Long id, @RequestParam String disponibilidad);*/
	
	@PutMapping("/id-medico/{id}/disponibilidad")
	void actualizarDisponibilidad(
	    @PathVariable("id") Long id, 
	    @RequestParam("disponibilidad") Long disponibilidad); // Cambiado a Long


	
	@GetMapping("/id-medico/{id:[0-9]+}/estado")
    String obtenerEstadoMedico(@PathVariable("id") Long id); 
}
