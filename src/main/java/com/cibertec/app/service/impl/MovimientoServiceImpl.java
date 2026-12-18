package com.cibertec.app.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cibertec.app.entity.Movimiento;
import com.cibertec.app.repository.MovimientoRepository;
import com.cibertec.app.service.MovimientoService;

@Service
public class MovimientoServiceImpl implements MovimientoService{
	
	private final MovimientoRepository movimientoRepository;

	public MovimientoServiceImpl(MovimientoRepository movimientoRepository) {
		super();
		this.movimientoRepository = movimientoRepository;
	}

	@Override
	public List<Movimiento> historialDeCuenta(Long idCuenta) {
		List<Movimiento> resultado = new ArrayList<>();
		for (Movimiento m : movimientoRepository.findAll()) {
			if (m.getCuenta().getIdcuenta().equals(idCuenta)) {
				resultado.add(m);
			}
		}
		return resultado;
	}

	@Override
	public List<Movimiento> historialPorCliente(Long idCliente) {
		List<Movimiento> resultado = new ArrayList<>();
		for (Movimiento m : movimientoRepository.findAll()) {
			if (m.getCuenta().getCliente().getIdcliente().equals(idCliente)) {
				resultado.add(m);
			}
		}
		return resultado;
	}

	@Override
	public List<Movimiento> porTransferencia(Long idTransferencia) {
		List<Movimiento> resultado = new ArrayList<>();
		for (Movimiento m : movimientoRepository.findAll()) {
			if (m.getTransferencia() != null && m.getTransferencia().getIdtransferencia().equals(idTransferencia)) {
				resultado.add(m);
			}
		}
		return resultado;
	}

}
