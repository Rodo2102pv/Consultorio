package com.rodo.pacientes.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.rodo.commons.dto.PacienteRequest;
import com.rodo.commons.dto.PacienteResponse;
import com.rodo.commons.enums.EstadoRegistro;
import com.rodo.commons.exceptions.RecursoNoEncontradoException;
import com.rodo.pacientes.entities.Paciente;
import com.rodo.pacientes.mappers.PacienteMapper;
import com.rodo.pacientes.repositories.PacienteRepository;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class PacienteServiceImpl implements PacienteService{
	
	private final PacienteRepository pacienteRepository;
	
	private final PacienteMapper pacienteMapper;

	
	@Override
	@Transactional(readOnly = true)
	public List<PacienteResponse> listar() {
		log.info("Listanding... ");
		
		return pacienteRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
				.map(pacienteMapper::entityToResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public PacienteResponse obtenerPorId(Long id) {
		// TODO Auto-generated method stub
		return pacienteMapper.entityToResponse(obtenerPacienteExp(id));
	}
	
	@Override
	@Transactional(readOnly = true)
	public PacienteResponse obtenerPacientePorIdSinEstado(Long id) {
		return pacienteMapper.entityToResponse(pacienteRepository.findById(id).orElseThrow(() -> 
		new RecursoNoEncontradoException("Paciente sin estado no encontrado con el id: "+id)));
	}

	@Override
	public PacienteResponse registrar(PacienteRequest request) {
		
		log.info("Registranding... {}"+request.nombre());
		
		validarTelefonoUnico(request.telefono());
		log.info("Validanding tel... {}"+request.telefono());
		
		//generarCorreo(request.nombre(), request.apellidoPaterno());
		
		//validarEmailUnico(request.email());
		log.info("Validanding email... {}"+request.email());
		
		Double imc = generarImc(request.peso(), 
				request.estatura());
		
		String nExp = generarExpd(request.telefono());
		
		
		Paciente paciente = pacienteRepository.save(pacienteMapper.requestToEntity(request, imc, nExp));
		
		log.info("Registrado ... {} ", request.nombre() + " " +request.apellidoPaterno());
		
		return pacienteMapper.entityToResponse(paciente);
	}

	@Override
	public PacienteResponse actualizar(PacienteRequest request, Long id) {
		
		Paciente paciente = obtenerPacienteExp(id);
		
		log.info("Actualizando informacion... {}", request.nombre());
		
		paciente.setNombre(request.nombre());
		paciente.setApellidoPaterno(request.apellidoPaterno());
		paciente.setApellidoMaterno(request.apellidoMaterno());
		paciente.setEmail(request.email());
		paciente.setEdad(request.edad());
		paciente.setEstatua(request.estatura());
		paciente.setPeso(request.peso());
		paciente.setTelefono(request.telefono());
		paciente.setDireccion(request.direccion());
		paciente.setEstadoRegistro(EstadoRegistro.ACTIVO);
		
		regenerarImc(paciente, request);
		regenerarExp(paciente, request);
		
		
		return pacienteMapper.entityToResponse(paciente);
	}

	@Override
	public void eliminar(Long id) {
		Paciente paciente = obtenerPacienteExp(id);
		log.info("Eliminanding... {}", id);
		paciente.setEstadoRegistro(EstadoRegistro.ELIMINADO);
		
		log.info("Paciente {} ha sido marcado como eliminado",id );
		
	}
	
	private Paciente obtenerPacienteExp(Long id) {
		log.info("Buscanding... {}", id);
		
		return pacienteRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(() -> 
		new RecursoNoEncontradoException("Paciente activo no encontrado :"+ id));
	}
	
	private void validarTelefonoUnico(String telefono) {
	    log.info("Validando unicidad del teléfono: {}", telefono);
	    
	    pacienteRepository.findByTelefonoAndEstadoRegistro(telefono, EstadoRegistro.ACTIVO)
	        .ifPresent(p -> {
	            throw new IllegalArgumentException("El teléfono " + telefono + " ya pertenece a un paciente activo con ID: " + p.getId());
	        });
	}

	
	private void validarEmailUnico(String email) {
	    log.info("Validando unicidad del correo: {}", email);
	    
	    pacienteRepository.findByEmailAndEstadoRegistro(email, EstadoRegistro.ACTIVO)
	        .ifPresent(p -> {
	            throw new IllegalArgumentException("El email " + email + " ya pertenece a un paciente activo con ID: " + p.getId());
	        });
	}
	
	private String generarCorreo (String nombre, String aP) {
		log.info("Generanding email ...");
		return String.format("%s.%s@gmail.com", nombre, aP).toLowerCase().replace(" ", "");
	}
	
	public Double generarImc(Double peso, Double estatura) {
		if (peso != null && estatura != null && estatura > 0) {
			return peso / Math.pow(estatura, 2);
		}
		return null;
	}
	
	private void regenerarImc(Paciente paciente, PacienteRequest request) {
		
		Double imc = generarImc(request.peso(), 
				request.estatura());
		
		paciente.setImc(imc);
	}
	
	private void regenerarExp(Paciente paciente, PacienteRequest request) {
		
		String expd= generarExpd(request.telefono());
		
		paciente.setNumExpediente(expd);
	}
	
	private String generarExpd(String telefono) {
		if(telefono == null || telefono.isEmpty()) {
			return "exp vacio";
		}
		
		StringBuilder expediente = new StringBuilder();
		
		for(char digito : telefono.toCharArray()) {
			expediente.append(digito).append("x");
		}
		return expediente.toString();
	}
	
}
