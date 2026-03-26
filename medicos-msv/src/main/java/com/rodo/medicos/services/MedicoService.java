package com.rodo.medicos.services;

import com.rodo.commons.dto.MedicoRequest;
import com.rodo.commons.dto.MedicoResponse;
import com.rodo.commons.services.CrudService;

public interface MedicoService extends CrudService<MedicoRequest, MedicoResponse>{

	
	MedicoResponse obtenerMedicoPorIdSinEstado(Long id);
	
	String obtenerEstadoPorId(Long id);

	void actualizarDisponibilidad(Long id, Long codigoDisponibilidad);
}
