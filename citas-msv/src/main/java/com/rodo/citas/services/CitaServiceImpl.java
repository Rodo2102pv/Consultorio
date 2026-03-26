package com.rodo.citas.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rodo.citas.dto.CitaRequest;
import com.rodo.citas.dto.CitaResponse;
import com.rodo.citas.entities.Cita;
import com.rodo.citas.enums.EstadoCita;
import com.rodo.citas.mappers.CitaMapper;
import com.rodo.citas.repositories.CitaRepository;
import com.rodo.commons.clients.MedicoClient;
import com.rodo.commons.clients.PacienteClient;
import com.rodo.commons.dto.MedicoResponse;
import com.rodo.commons.dto.PacienteResponse;
import com.rodo.commons.enums.DisponibilidadMedico;
import com.rodo.commons.enums.EstadoRegistro;
import com.rodo.commons.exceptions.RecursoNoEncontradoException;


import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@AllArgsConstructor
@Slf4j
@Transactional
public class CitaServiceImpl implements CitaService {
	
	private final CitaRepository citaRepository;
	
	private final CitaMapper citaMapper;
	
	private final PacienteClient pacienteClient;
	
	private final MedicoClient medicoClient;
	
	
	@Override
	@Transactional(readOnly = true)
	public List<CitaResponse> listar() {
		log.info("Listado de todas las citas activas solicitado");
		return citaRepository.findByEstadoRegistro(EstadoRegistro.ACTIVO).stream()
				.map(cita ->
					citaMapper.entityToResponse(
							cita,
							obtenerPacienteResponseSinEstado(cita.getIdPaciente()),
							obtenerMedicoResponseSinEstado(cita.getIdMedico()))
				).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public CitaResponse obtenerPorId(Long id) {
		Cita cita = obtenerCitaOException(id);
		return citaMapper.entityToResponse(
				cita,
				obtenerPacienteResponseSinEstado(cita.getIdPaciente()),
				obtenerMedicoResponseSinEstado(cita.getIdMedico()));
	}
	
	@Override
	@Transactional(readOnly = true)
	public CitaResponse obtenerCitaPorIdSinEstado(Long id) {
		log.info("Buscando Cita sin estado con id: {}", id);
		
		Cita cita = citaRepository.findById(id).orElseThrow(() -> 
			new RecursoNoEncontradoException("Cita sin estado no encontrada con id: " + id));
		
		return citaMapper.entityToResponse(
				cita,
				obtenerPacienteResponseSinEstado(cita.getIdPaciente()),
				obtenerMedicoResponseSinEstado(cita.getIdMedico()));
	}

	@Override
	public CitaResponse registrar(CitaRequest request) {
	    log.info("Registrando nueva Cita: {}", request);
	    
	    validarPacienteSinCitasActivas(request.idPaciente());

	    PacienteResponse paciente = obtenerPacienteResponse(request.idPaciente());
	    MedicoResponse medico = obtenerMedicoResponse(request.idMedico());
	    
	    String estadoActualMedico = medico.disponibilidad(); 
	    
	    if (!DisponibilidadMedico.DISPONIBLE.name().equalsIgnoreCase(estadoActualMedico) 
	         && !DisponibilidadMedico.DISPONIBLE.getDescripcion().equalsIgnoreCase(estadoActualMedico)) {
	        throw new IllegalStateException("El médico no está disponible para asignar nuevas citas.");
	    }
	    
	    Cita cita = citaMapper.requestToEntity(request);


	    cita.setEstadoCita(EstadoCita.PENDIENTE); 
	    
	    cita = citaRepository.save(cita);
	    
	    medicoClient.actualizarDisponibilidad(cita.getIdMedico(), DisponibilidadMedico.NO_DISPONIBLE.getCodigo());
	    
	    log.info("Cita registrada exitosamente: {}", cita);
	    return citaMapper.entityToResponse(cita, paciente, medico);
	}

	@Override
	public CitaResponse actualizar(CitaRequest request, Long id) {
	    Cita cita = obtenerCitaOException(id);
	    log.info("Actualizando Cita con id: {}", id);


	    EstadoCita estadoActual = cita.getEstadoCita();
	    if (estadoActual != EstadoCita.PENDIENTE && estadoActual != EstadoCita.CONFIRMADA) {
	        throw new IllegalStateException(
	            "La cita solo puede actualizarse si se encuentra en estado PENDIENTE o CONFIRMADA.");
	    }

	    PacienteResponse paciente = obtenerPacienteResponse(request.idPaciente());
	    MedicoResponse medico = obtenerMedicoResponse(request.idMedico());


	    if (!cita.getIdMedico().equals(request.idMedico())) {


	        String estadoNuevoMedico = medico.disponibilidad(); 
	        
	        if (!DisponibilidadMedico.DISPONIBLE.name().equalsIgnoreCase(estadoNuevoMedico) 
	             && !DisponibilidadMedico.DISPONIBLE.getDescripcion().equalsIgnoreCase(estadoNuevoMedico)) {
	            throw new IllegalStateException("El nuevo médico seleccionado no está disponible.");
	        }

	        medicoClient.actualizarDisponibilidad(cita.getIdMedico(), DisponibilidadMedico.DISPONIBLE.getCodigo());


	        medicoClient.actualizarDisponibilidad(request.idMedico(), DisponibilidadMedico.NO_DISPONIBLE.getCodigo());
	    }


	    citaMapper.updateEntityFromRequest(request, cita);
	    
	    log.info("Cita actualizada exitosamente con id: {}", id);
	    return citaMapper.entityToResponse(cita, paciente, medico);
	}

	@Override
	public void eliminar(Long id) {
	    Cita cita = obtenerCitaOException(id);
	    log.info("Eliminando Cita con id: {}", id);
	    
	    validarEstadoCitaAlEliminar(cita); 


	    medicoClient.actualizarDisponibilidad(cita.getIdMedico(), DisponibilidadMedico.DISPONIBLE.getCodigo());
	    
	    cita.setEstadoRegistro(EstadoRegistro.ELIMINADO);
	    log.info("Cita con id {} ha sido marcada como eliminada", id);
	}
	
	private Cita obtenerCitaOException(Long id) {
		log.info("Buscando Cita activa con id: {}", id);
		
		return citaRepository.findByIdAndEstadoRegistro(id, EstadoRegistro.ACTIVO).orElseThrow(() ->
				new RecursoNoEncontradoException("Cita activa no encontrado con id: " + id));
	}
	
	private void validarEstadoCitaAlEliminar(Cita cita) {
		if (cita.getEstadoCita() == EstadoCita.CONFIRMADA || cita.getEstadoCita() == EstadoCita.EN_CURSO) {
			throw new IllegalStateException("No se puede eliminar una cita " +
            		EstadoCita.CONFIRMADA.getDescripcion() + " o "
            		+ EstadoCita.EN_CURSO.getDescripcion());
		}
	}
	
	private PacienteResponse obtenerPacienteResponse(Long idPaciente) {
	    return pacienteClient.obtenerPacientePorId(idPaciente);
	}

	
	private PacienteResponse obtenerPacienteResponseSinEstado(Long idPaciente) {
		return pacienteClient.obtenerPacientePorIdSinEstado(idPaciente);
	}
	
	private MedicoResponse obtenerMedicoResponse(Long idPaciente) {
		return medicoClient.obtenerMedicoPorId(idPaciente);
	}
	
	private MedicoResponse obtenerMedicoResponseSinEstado(Long idPaciente) {
		return medicoClient.obtenerMedicoPorIdSinEstado(idPaciente);
	}
	
	@Override
	public CitaResponse cambiarEstado(Long idCita, Long idEstadoNuevo) {
	    Cita cita = obtenerCitaOException(idCita);
	    log.info("Cambiando estado de Cita con id: {} a nuevo estado id: {}", idCita, idEstadoNuevo);

	    EstadoCita estadoActual = cita.getEstadoCita();
	    EstadoCita estadoNuevo = EstadoCita.fromCodigo(idEstadoNuevo);

	    if (!esTransicionValida(estadoActual, estadoNuevo)) {
	        throw new IllegalArgumentException(
	            "Transición no permitida: No se puede pasar de " + estadoActual.name() + " a " + estadoNuevo.name());
	    }


	    cita.setEstadoCita(estadoNuevo);

	    Long codigoDisponibilidad = obtenerDisponibilidadPorEstadoCita(estadoNuevo);
	    medicoClient.actualizarDisponibilidad(cita.getIdMedico(), codigoDisponibilidad);


	    PacienteResponse paciente = obtenerPacienteResponse(cita.getIdPaciente());
	    MedicoResponse medico = obtenerMedicoResponse(cita.getIdMedico());
	    
	    log.info("Estado de Cita actualizado exitosamente");
	    return citaMapper.entityToResponse(cita, paciente, medico);
	}


	/*public CitaRequest actualizarEstadoCita(CitaRequest requestOriginal, Long nuevoEstadoId) {
	    EstadoCita actual = EstadoCita.fromCodigo(requestOriginal.idEstadoCita());
	    EstadoCita nuevo = EstadoCita.fromCodigo(nuevoEstadoId);

	    if (!esTransicionValida(actual, nuevo)) {
	        throw new IllegalArgumentException("Cambio de estado no permitido.");
	    }


	    return new CitaRequest(
	        requestOriginal.idPaciente(),
	        requestOriginal.idMedico(),
	        requestOriginal.fechaCita(),
	        requestOriginal.sintomas(),
	        nuevo.getCodigo()
	    );
	}*/
	    private boolean esTransicionValida(EstadoCita actual, EstadoCita nuevo) {
	        return switch (actual) {
	            case PENDIENTE -> nuevo == EstadoCita.CONFIRMADA || nuevo == EstadoCita.CANCELADA;
	            case CONFIRMADA -> nuevo == EstadoCita.EN_CURSO || nuevo == EstadoCita.CANCELADA;
	            case EN_CURSO -> nuevo == EstadoCita.FINALIZADA;
	            case FINALIZADA, CANCELADA -> false;
	     };
	 }
	    
	    private Long obtenerDisponibilidadPorEstadoCita(EstadoCita estado) {
	        return switch (estado) {
	            case PENDIENTE, CONFIRMADA -> DisponibilidadMedico.NO_DISPONIBLE.getCodigo();
	            case EN_CURSO -> DisponibilidadMedico.EN_CONSULTA.getCodigo();
	            case FINALIZADA, CANCELADA -> DisponibilidadMedico.DISPONIBLE.getCodigo();
	        };
	    }
	    
	    @Override
		@Transactional(readOnly = true)
		public Boolean pacienteTieneCitasActivas(Long idPaciente) {
			return citaRepository.existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
					idPaciente, 
					List.of(EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO), 
					EstadoRegistro.ACTIVO);
		}

		@Override
		@Transactional(readOnly = true)
		public Boolean medicoTieneCitasActivas(Long idMedico) {
			return citaRepository.existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
					idMedico, 
					List.of(EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO), 
					EstadoRegistro.ACTIVO);
		}
		
		private void validarPacienteSinCitasActivas(Long idPaciente) {
		    boolean tieneCitas = citaRepository.existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
		            idPaciente, 
		            List.of(EstadoCita.PENDIENTE, EstadoCita.CONFIRMADA, EstadoCita.EN_CURSO), 
		            EstadoRegistro.ACTIVO);
		    
		    if (tieneCitas) {
		        throw new IllegalStateException(
		            "El paciente ya tiene una cita activa (PENDIENTE, CONFIRMADA o EN_CURSO) y no puede registrar otra."
		        );
		    }
		}
	
}
