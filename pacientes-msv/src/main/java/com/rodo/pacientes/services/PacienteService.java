package com.rodo.pacientes.services;

import com.rodo.commons.dto.PacienteRequest;
import com.rodo.commons.dto.PacienteResponse;
import com.rodo.commons.services.CrudService;

public interface PacienteService extends CrudService<PacienteRequest, PacienteResponse>{
	
	PacienteResponse obtenerPacientePorIdSinEstado(Long id);

}
