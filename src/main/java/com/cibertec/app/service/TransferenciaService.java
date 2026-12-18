package com.cibertec.app.service;

import java.time.LocalDateTime;
import java.util.List;

import com.cibertec.app.entity.Transferencia;

public interface TransferenciaService {
	
	Transferencia realizarTransferencia(Transferencia transferencia);
	public List<Transferencia> listarTodasTransferencias();
	public Transferencia buscarTransferenciaById(Long id);
	Transferencia buscarPorCodigo(String codigo);
	List<Transferencia> listarTransferenciasPorCliente(Long idcliente);
	List<Transferencia> listarTransferenciasPorEstado(String estado);
	List<Transferencia> listartransferenciasPorFecha(LocalDateTime inicio, LocalDateTime fin);
	List<Transferencia> listarTransferenciasPorClienteYEstado(Long idcliente, String estado);
}