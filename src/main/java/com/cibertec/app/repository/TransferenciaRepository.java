package com.cibertec.app.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.cibertec.app.entity.Transferencia;

@Repository
public interface TransferenciaRepository  extends JpaRepository<Transferencia, Long>{

	@Query("SELECT t FROM Transferencia t WHERE t.codigo_transferencia = :codigo")
	Optional<Transferencia> buscarPorCodigo(@Param("codigo")String codigo);
	
	List<Transferencia> findByEstado(String estado);
	
	List<Transferencia> findByFechaBetween(LocalDateTime inicio, LocalDateTime fin);
	
	@Query("SELECT t FROM Transferencia t WHERE t.cuentaOrigen.cliente.idcliente= :idcliente OR t.cuentaDestino.cliente.idcliente = :idcliente ORDER BY t.fecha DESC")
	List<Transferencia> listarPorCliente(@Param("idcliente") Long idcliente);

	@Query("SELECT t FROM Transferencia t WHERE(t.cuentaOrigen.cliente.idcliente = :idcliente OR t.cuentaDestino.cliente.idcliente = :idcliente) AND t.estado = :estado ORDER BY t.fecha DESC")
	List<Transferencia>listarPorClienteYEstado(@Param("idcliente") Long idcliente, @Param("estado") String estado);
}