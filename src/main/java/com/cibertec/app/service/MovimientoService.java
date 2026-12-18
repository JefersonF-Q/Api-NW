package com.cibertec.app.service;

import java.util.List;
import com.cibertec.app.entity.Movimiento;

public interface MovimientoService {
	
	 List<Movimiento> historialDeCuenta(Long idCuenta);

	 List<Movimiento> historialPorCliente(Long idCliente);

	 List<Movimiento> porTransferencia(Long idTransferencia);

}
