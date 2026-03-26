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

import jakarta.validation.Valid;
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
	
	
	@PutMapping("/{idMedico}/disponibilidad/{idDisponibilidad}")
	public ResponseEntity<Void> cambiarDisponibilidad(
	        @PathVariable("idMedico") 
	        @Positive(message = "El ID del médico debe ser positivo") Long idMedico, 
	        @PathVariable("idDisponibilidad") 
	        @Positive(message = "El ID de la disponibilidad debe ser positivo") Long idDisponibilidad) {
	    
	    service.actualizarDisponibilidad(idMedico, idDisponibilidad);
	    
	    return ResponseEntity.ok().build();
	}
	
	@PutMapping("/id-medico/{id}/disponibilidad")
	public ResponseEntity<Void> actualizarDisponibilidad(
			@Valid @PathVariable Long id, 
	        @RequestParam Long disponibilidad) { // Cambiado String por Long
	    
	    service.actualizarDisponibilidad(id, disponibilidad);
	    return ResponseEntity.noContent().build();
	}


}