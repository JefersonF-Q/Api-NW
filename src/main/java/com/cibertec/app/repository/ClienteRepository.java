package com.cibertec.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.cibertec.app.entity.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
	
	@Query("SELECT c FROM Cliente c WHERE UPPER(c.rol.descripcion) = 'CLIENTE'")
	List<Cliente> listarSoloClientes();

	Cliente findByDni(String dni);

	boolean existsByDni(String dni);

	boolean existsByCorreo(String correo);
	
	//
	Cliente findByCorreo(String correo);
}