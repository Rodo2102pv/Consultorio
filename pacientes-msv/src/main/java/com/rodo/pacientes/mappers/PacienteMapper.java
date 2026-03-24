package com.rodo.pacientes.mappers;

import org.springframework.stereotype.Component;

import com.rodo.commons.dto.PacienteRequest;
import com.rodo.commons.dto.PacienteResponse;
import com.rodo.commons.enums.EstadoRegistro;
import com.rodo.commons.mappers.CommonMapper;
import com.rodo.pacientes.entities.Paciente;


@Component
public class PacienteMapper implements CommonMapper<PacienteRequest, PacienteResponse, Paciente> {

	@Override
	public Paciente requestToEntity(PacienteRequest request) {
		if (request == null) return null;
		
		return Paciente.builder()
				.nombre(request.nombre())
				.apellidoPaterno(request.apellidoPaterno())
				.apellidoMaterno(request.apellidoMaterno())
				.email(request.email())
				.edad(request.edad())
				.estatua(request.estatura())
				.peso(request.peso())
				.telefono(request.telefono())
				.direccion(request.direccion())
				.estadoRegistro(EstadoRegistro.ACTIVO)
				.build();
				
	}

	public Paciente requestToEntity(PacienteRequest request, Double imc, String exp) {
		if (request == null) return null;
		
		Paciente paciente = requestToEntity(request);
		paciente.setImc(imc);
		paciente.setNumExpediente(exp);
		
		return paciente;
	}
	
	@Override
	public PacienteResponse entityToResponse(Paciente entity) {
		// TODO Auto-generated method stub
		if (entity == null) return null;
		
		return new PacienteResponse(
				entity.getId(),
				String.join(" ",entity.getNombre(),
					entity.getApellidoPaterno(), 
					entity.getApellidoMaterno()),
				entity.getEdad(),
				entity.getPeso(),
				entity.getEstatua(),
				entity.getImc(),
				entity.getEmail(),
				entity.getTelefono(),
				entity.getDireccion(),
				entity.getNumExpediente());
	}

	@Override
	public Paciente updateEntityFromRequest(PacienteRequest request, Paciente entity) {
		// TODO Auto-generated method stub
		if (entity == null || request == null)return null;
		
		entity.setNombre(request.nombre());
		entity.setApellidoPaterno(request.apellidoPaterno());
		entity.setApellidoMaterno(request.apellidoMaterno());
		entity.setEmail(request.email().toLowerCase());
		entity.setEdad(request.edad());
		entity.setEstatua(request.estatura());
		entity.setPeso(request.peso());
		entity.setTelefono(request.telefono());
		entity.setDireccion(request.direccion());
		
		return entity;
	}

	

	
}
