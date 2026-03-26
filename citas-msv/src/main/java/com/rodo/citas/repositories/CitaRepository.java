package com.rodo.citas.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import com.rodo.citas.entities.Cita;
import com.rodo.citas.enums.EstadoCita;
import com.rodo.commons.enums.EstadoRegistro;


import java.util.List;
import java.util.Optional;


@Repository
public interface CitaRepository extends JpaRepository<Cita, Long> {
	
	List<Cita> findByEstadoRegistro(EstadoRegistro estadoRegistro);
	
	Optional<Cita> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);
	
	boolean existsByIdPacienteAndEstadoCitaInAndEstadoRegistro(
			Long idPaciente, List<EstadoCita> estados, EstadoRegistro estadoRegistro);
	
	boolean existsByIdMedicoAndEstadoCitaInAndEstadoRegistro(
			Long idMedico, List<EstadoCita> estados, EstadoRegistro estadoRegistro);

}