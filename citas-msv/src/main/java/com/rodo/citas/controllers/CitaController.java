package com.rodo.citas.controllers;

import com.rodo.citas.mappers.CitaMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
	
	@GetMapping("/paciente/{idPaciente}/tiene-citas-activas")
	public ResponseEntity<Boolean> pacienteTieneCitasActivas(@PathVariable Long idPaciente) {
		return ResponseEntity.ok(service.pacienteTieneCitasActivas(idPaciente));
	}

	@GetMapping("/medico/{idMedico}/tiene-citas-activas")
	public ResponseEntity<Boolean> medicoTieneCitasActivas(@PathVariable Long idMedico) {
		return ResponseEntity.ok(service.medicoTieneCitasActivas(idMedico));
	}
	
	@PatchMapping("/{idCita}/estado/{idEstado}")
    public ResponseEntity<CitaResponse> cambiarEstado(
            @PathVariable("idCita") Long idCita, 
            @PathVariable("idEstado") Long idEstado) {
        
        CitaResponse response = service.cambiarEstado(idCita, idEstado);
        return ResponseEntity.ok(response);
    }

}
