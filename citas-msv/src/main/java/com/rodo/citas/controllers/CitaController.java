package com.rodo.citas.controllers;

import com.rodo.citas.mappers.CitaMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.rodo.citas.dto.CitaRequest;
import com.rodo.citas.dto.CitaResponse;
import com.rodo.citas.services.CitaService;
import com.rodo.commons.controllers.CommonController;
import com.rodo.commons.dto.PacienteRequest;
import com.rodo.commons.dto.PacienteResponse;

import jakarta.validation.constraints.Positive;

@RestController
@Validated
public class CitaController extends CommonController<CitaRequest, CitaResponse, CitaService> {

	public CitaController(CitaService service) {
		super(service);
	}
	
	@GetMapping("/id-cita/{id}")
	public ResponseEntity<CitaResponse> obtenerCitaPorIdSinEstado(
			@PathVariable
			@Positive(message = "El ID debe ser positivo") Long id) {
		return ResponseEntity.ok(service.obtenerCitaPorIdSinEstado(id));
	}

}
