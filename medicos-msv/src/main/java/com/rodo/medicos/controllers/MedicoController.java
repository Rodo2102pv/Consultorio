package com.rodo.medicos.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rodo.commons.controllers.CommonController;
import com.rodo.commons.dto.MedicoRequest;
import com.rodo.commons.dto.MedicoResponse;
import com.rodo.medicos.services.MedicoService;

import jakarta.validation.constraints.Positive;

@RestController
@Validated
public class MedicoController extends CommonController<MedicoRequest, MedicoResponse, MedicoService> {

	public MedicoController(MedicoService service) {
		super(service);
	}
	
	@GetMapping("/id-medico/{id:[0-9]+}")
	public ResponseEntity<MedicoResponse> obtenerMedicoPorIdSinEstado(
			@PathVariable
			@Positive(message = "El ID debe ser positivo") Long id) {
		return ResponseEntity.ok(service.obtenerMedicoPorIdSinEstado(id));
	}
	
	@GetMapping("/id-medico/{id:[0-9]+}/estado")
	public ResponseEntity<String> obtenerEstadoMedico(@PathVariable Long id) {
	    // Tu lógica para obtener solo el estado (ej: "ACTIVO")
	    return ResponseEntity.ok(service.obtenerEstadoPorId(id)); 
	}
	
	
	/*@PutMapping("/id-medico/{id}/disponibilidad")
	public ResponseEntity<Void> actualizarDisponibilidad(
	        @PathVariable Long id, 
	        @RequestParam String disponibilidad) {
	    
	    service.actualizarDisponibilidad(id, disponibilidad);
	    return ResponseEntity.noContent().build(); // Devuelve 204 si todo sale bien
	}*/
	
	@PutMapping("/id-medico/{id}/disponibilidad")
	public ResponseEntity<Void> actualizarDisponibilidad(
	        @PathVariable Long id, 
	        @RequestParam Long disponibilidad) { // Cambiado String por Long
	    
	    service.actualizarDisponibilidad(id, disponibilidad);
	    return ResponseEntity.noContent().build();
	}


}