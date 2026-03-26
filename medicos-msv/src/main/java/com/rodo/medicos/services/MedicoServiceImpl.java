package com.rodo.medicos.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.rodo.commons.clients.CitaClient;
import com.rodo.commons.dto.MedicoRequest;
import com.rodo.commons.dto.MedicoResponse;
import com.rodo.commons.enums.DisponibilidadMedico;
import com.rodo.commons.enums.EspecialidadMedico;
import com.rodo.commons.enums.EstadoRegistro;
import com.rodo.commons.exceptions.RecursoNoEncontradoException;
import com.rodo.medicos.entities.Medico;
import com.rodo.medicos.mappers.MedicoMapper;
import com.rodo.medicos.repositories.MedicoRepository;
import org.springframework.transaction.annotation.Transactional;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class MedicoServiceImpl implements MedicoService {
	
	private final MedicoRepository medicoRepository;
	
	private final MedicoMapper medicoMapper;
	
	private final CitaClient citaClient;

	
	@Override
	@Transactional(readOnly = true)
	public List<MedicoResponse> listar() {
		log.info("Listado de todos los médicos activos solicitado");
		return medicoRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
				.map(medicoMapper::entityToResponse).toList();
	}
	
	@Override
	public void actualizarDisponibilidad(Long idMedico, Long codigoDisponibilidad) {
	    // 1. Validar que el médico exista y esté activo
	    Medico medico = obtenerMedicoOException(idMedico);

	    // 2. REGLA CRÍTICA: Validar que NO tenga citas activas (CONFIRMADAS o EN_CURSO)
	    Boolean tieneCitasActivas = citaClient.medicoTieneCitasActivas(idMedico);
	    if (Boolean.TRUE.equals(tieneCitasActivas)) {
	        throw new IllegalStateException(
	            "No se puede cambiar la disponibilidad manualmente: el médico tiene citas CONFIRMADAS o EN_CURSO."
	        );
	    }

	    // 3. Proceder con la actualización
	    DisponibilidadMedico estadoEnum = DisponibilidadMedico.fromCodigo(codigoDisponibilidad);
	    medicoRepository.actualizarDisponibilidad(idMedico, estadoEnum);
	    
	    log.info("Disponibilidad del médico con id {} actualizada manualmente a {}", idMedico, estadoEnum.name());
	}


	@Override
	@Transactional(readOnly = true)
	public MedicoResponse obtenerPorId(Long id) {
		return medicoMapper.entityToResponse(obtenerMedicoOException(id));
	}
	
	@Override
	@Transactional(readOnly = true)
	public MedicoResponse obtenerMedicoPorIdSinEstado(Long id) {
		log.info("Buscando Médico sin estado con id: {}", id);
		return medicoMapper.entityToResponse(medicoRepository.findById(id).orElseThrow(() ->
				new RecursoNoEncontradoException("Médico sin estado no encontrado con id: " + id)));
	}
	

	@Override
	public MedicoResponse registrar(MedicoRequest request) {
		log.info("Registrando nuevo Médico: {}", request.nombre());
		
		validarEmailUnico(request.email());
		validarTelefonoUnico(request.telefono());
		validarCedulaUnica(request.cedulaProfesional());
		
		Medico medico = medicoMapper.requestToEntity(request);
		
		medico.setEspecialidadMedico(EspecialidadMedico.fromCodigo(request.idEspecialidad()));
		medico.setDisponibilidadMedico(DisponibilidadMedico.DISPONIBLE);
		
		medicoRepository.save(medico);
		
		log.info("Médico registrado con éxito: {}", medico.getNombre());
		return medicoMapper.entityToResponse(medico);
	}

	@Override
	public MedicoResponse actualizar(MedicoRequest request, Long id) {
		Medico medico = obtenerMedicoOException(id);
		
		log.info("Actualizando Paciente con id: {}", id);
		
		validarCambiosUnicos(request, id);
		
		medicoMapper.updateEntityFromRequest(request, medico);
		
		medico.setEspecialidadMedico(EspecialidadMedico.fromCodigo(request.idEspecialidad()));
		
		log.info("Médico actualizado con éxito: {}", id);

        return medicoMapper.entityToResponse(medico);
	}

	@Override
	public void eliminar(Long id) {
		Medico medico = obtenerMedicoOException(id);
		
		validarCitasActivas(id);
		
		medico.setEstadoRegistro(EstadoRegistro.ELIMINADO);
		
		log.info("Médico con id {} ha sido marcado como eliminado", id);
		
	}
	
	private Medico obtenerMedicoOException(Long id) {
		log.info("Buscando Médico activo con id: {}", id);
		
		return medicoRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(() ->
				new RecursoNoEncontradoException("Médico activo no encontrado con id: " + id));
	}
	
	private void validarEmailUnico(String email) {
		log.info("Validando email único...");
		if(medicoRepository.existsByEmailAndEstadoRegistro(email.toLowerCase(), EstadoRegistro.ACTIVO)) {
			throw new IllegalStateException("Ya existe un Médico registrado con el email: " + email);
		}
	}
	
	private void validarTelefonoUnico(String telefono) {
		log.info("Validando teléfono único...");
		if(medicoRepository.existsByTelefonoAndEstadoRegistro(telefono, EstadoRegistro.ACTIVO)) {
			throw new IllegalStateException("Ya existe un Médico registrado con el teléfono: " + telefono);
		}
	}
	
	private void validarCedulaUnica(String cedula) {
		log.info("Validando cédula única...");
		if(medicoRepository.existsByCedulaProfesionalAndEstadoRegistro(cedula, EstadoRegistro.ACTIVO)) {
			throw new IllegalStateException("Ya existe un Médico registrado con la cédula: " + cedula);
		}
	}
	
	private void validarCambiosUnicos(MedicoRequest request, Long id) {
		if(medicoRepository.existsByEmailAndIdNotAndEstadoRegistro(request.email().toLowerCase(), id, EstadoRegistro.ACTIVO)) {
			throw new IllegalStateException("Ya existe otro Médico registrado con el email: " + request.email()); // Corregido el texto
		}
		
		if(medicoRepository.existsByTelefonoAndIdNotAndEstadoRegistro(request.telefono().toLowerCase(), id, EstadoRegistro.ACTIVO)) {
			throw new IllegalStateException("Ya existe otro Médico registrado con el teléfono: " + request.telefono()); // Corregido el texto
		}
		
		if(medicoRepository.existsByCedulaProfesionalAndIdNotAndEstadoRegistro(request.cedulaProfesional(), id, EstadoRegistro.ACTIVO)) {
			throw new IllegalStateException("Ya existe otro Médico registrado con la cédula: " + request.cedulaProfesional());
		}
	}
	
	private void validarCitasActivas(Long idMedico) {
		Boolean tieneCitas = citaClient.medicoTieneCitasActivas(idMedico);
		if (Boolean.TRUE.equals(tieneCitas)) {
			throw new IllegalStateException("No se puede eliminar el médico porque tiene citas CONFIRMADAS o EN_CURSO.");
		}
	}
}
	

