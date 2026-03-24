package com.rodo.pacientes.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rodo.pacientes.entities.Paciente;
import java.util.List;
import java.util.Optional;

import com.rodo.commons.enums.EstadoRegistro;



@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {

	Optional<Paciente> findByIdAndEstadoRegistro(Long id, EstadoRegistro estadoRegistro);
	
	List<Paciente> findByEstadoRegistro(EstadoRegistro estadoRegistro);
	
	Optional<Paciente> findByTelefonoAndEstadoRegistro(String tel, EstadoRegistro estadoRegistro);
	
	Optional<Paciente> findByEmailAndEstadoRegistro(String telefono, EstadoRegistro estadoRegistro);
	
	//boolean findBfindByEmailAndIdNotAndEstadoRegistro(String email, Long id, EstadoRegistro estadoRegistro);
}
