package com.rodo.citas.services;

import com.rodo.citas.dto.CitaRequest;
import com.rodo.citas.dto.CitaResponse;
import com.rodo.commons.services.CrudService;

public interface CitaService extends CrudService<CitaRequest, CitaResponse>{
	
	CitaResponse obtenerCitaPorIdSinEstado(Long id);

}
