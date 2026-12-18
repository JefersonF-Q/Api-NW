package com.cibertec.app.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.app.entity.Cuenta;
import com.cibertec.app.entity.Movimiento;
import com.cibertec.app.entity.Transferencia;
import com.cibertec.app.repository.CuentaRepository;
import com.cibertec.app.repository.MovimientoRepository;
import com.cibertec.app.repository.TransferenciaRepository;
import com.cibertec.app.service.TransferenciaService;

import jakarta.transaction.Transactional;

@Service
public class TransferenciaServiceImpl implements TransferenciaService {
	
		private static final String CUENTA_ACTIVA = "Activa";
		private static final String TRANSFERENCIA_COMPLETADA = "Exitosas";
		private static final String TRANSFERENCIA_FALLIDA = "Fallida";
		private static final String MOVIMIENTO_ENVIADA = "Transferencia enviada";
		private static final String MOVIMIENTO_RECIBIDA = "Transferencia recibida";
		private static final DateTimeFormatter FORMATO_CODIGO = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
	 
		@Autowired
		private CuentaRepository cuentaRepository;
	 
		@Autowired
		private MovimientoRepository movimientoRepository;	

	@Autowired
	private TransferenciaRepository transferenciaRepository;

	@Override
	@Transactional
	public Transferencia realizarTransferencia(Transferencia transferencia) {
		 
		if (transferencia == null || transferencia.getCuentaOrigen() == null
				|| transferencia.getCuentaOrigen().getIdcuenta() == null) {
			throw new RuntimeException("Debes seleccionar la cuenta de origen");
		}
		if (transferencia.getCuentaDestino() == null
				|| transferencia.getCuentaDestino().getNumero_cuenta() == null
				|| transferencia.getCuentaDestino().getNumero_cuenta().isBlank()) {
			throw new RuntimeException("Debes indicar el número de la cuenta destino");
		}
 
		BigDecimal monto = transferencia.getMonto();
		if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
			throw new RuntimeException("El monto debe ser mayor a 0");
		}
		if (monto.stripTrailingZeros().scale() > 2) {
			throw new RuntimeException("El monto solo puede tener hasta 2 decimales");
		}
 
		Long idOrigen = transferencia.getCuentaOrigen().getIdcuenta();
		String numeroDestino = transferencia.getCuentaDestino().getNumero_cuenta().trim();
 
		Cuenta destinoBuscada = cuentaRepository.findByNumeroCuenta(numeroDestino)
				.orElseThrow(() -> new RuntimeException("La cuenta destino no existe"));
		Long idDestino = destinoBuscada.getIdcuenta();
 
		if (idOrigen.equals(idDestino)) {
			throw new RuntimeException("No puedes transferir a la misma cuenta");
		}
 
		Cuenta primera = obtenerCuentaBloqueada(Math.min(idOrigen, idDestino));
		Cuenta segunda = obtenerCuentaBloqueada(Math.max(idOrigen, idDestino));
		Cuenta origen = primera.getIdcuenta().equals(idOrigen) ? primera : segunda;
		Cuenta destino = (origen == primera) ? segunda : primera;
 
		Transferencia nueva = new Transferencia();
		nueva.setCodigo_transferencia(generarCodigo());
		nueva.setCuentaOrigen(origen);
		nueva.setCuentaDestino(destino);
		nueva.setMonto(monto);
		nueva.setFecha(LocalDateTime.now());
 
		String motivo = validarOperacion(origen, destino, monto);
		if (motivo != null) {
			nueva.setEstado(TRANSFERENCIA_FALLIDA);
			nueva.setMotivo(motivo);
			
			return transferenciaRepository.save(nueva);
		}
 
		BigDecimal saldoOrigenAnterior = saldoDe(origen);
		BigDecimal saldoDestinoAnterior = saldoDe(destino);
 
		origen.setSaldo(saldoOrigenAnterior.subtract(monto));
		destino.setSaldo(saldoDestinoAnterior.add(monto));
		cuentaRepository.save(origen);
		cuentaRepository.save(destino);
 
		nueva.setEstado(TRANSFERENCIA_COMPLETADA);
		Transferencia guardada = transferenciaRepository.save(nueva);
 
		registrarMovimiento(origen, guardada, MOVIMIENTO_ENVIADA, monto,
				saldoOrigenAnterior, origen.getSaldo());
		registrarMovimiento(destino, guardada, MOVIMIENTO_RECIBIDA, monto,
				saldoDestinoAnterior, destino.getSaldo());
 
		return guardada;
	}
 
 
	private Cuenta obtenerCuentaBloqueada(Long idCuenta) {
		return cuentaRepository.buscarPorIdConBloqueo(idCuenta)
				.orElseThrow(() -> new RuntimeException("Cuenta no encontrada: " + idCuenta));
	}
 
	private String validarOperacion(Cuenta origen, Cuenta destino, BigDecimal monto) {
		if (!CUENTA_ACTIVA.equals(origen.getEstado())) {
			return "Tu cuenta de origen está bloqueada";
		}
		if (!CUENTA_ACTIVA.equals(destino.getEstado())) {
			return "La cuenta de destino no puede recibir transferencias";
		}
		if (saldoDe(origen).compareTo(monto) < 0) {
			return "Saldo insuficiente";
		}
		return null;
	}
 
	private BigDecimal saldoDe(Cuenta cuenta) {
		return cuenta.getSaldo() == null ? BigDecimal.ZERO : cuenta.getSaldo();
	}
 
	private String generarCodigo() {
		String codigo;
		do {
			codigo = "TRF-" + LocalDateTime.now().format(FORMATO_CODIGO)
					+ "-" + ThreadLocalRandom.current().nextInt(1000, 10000);
		} while (transferenciaRepository.buscarPorCodigo(codigo).isPresent());
		return codigo;
	}
 

	private void registrarMovimiento(Cuenta cuenta, Transferencia transferencia, String tipo,
			BigDecimal monto, BigDecimal saldoAnterior, BigDecimal saldoPosterior) {
		Movimiento movimiento = new Movimiento();
		movimiento.setCuenta(cuenta);
		movimiento.setTransferencia(transferencia);
		movimiento.setTipoMovimiento(tipo);
		movimiento.setMonto(monto);
		movimiento.setSaldoAnterior(saldoAnterior);
		movimiento.setSaldoPosterior(saldoPosterior);
		movimientoRepository.save(movimiento);
	}

	@Override
	public List<Transferencia> listarTodasTransferencias() {
		return transferenciaRepository.findAll();
	}

	@Override
	public Transferencia buscarTransferenciaById(Long id) {
		return transferenciaRepository.findById(id).orElse(null);
	}

	@Override
	public Transferencia buscarPorCodigo(String codigo) {
		return transferenciaRepository.buscarPorCodigo(codigo).orElse(null);
	}

	@Override
	public List<Transferencia> listarTransferenciasPorCliente(Long idcliente) {
		return transferenciaRepository.listarPorCliente(idcliente);
	}

	@Override
	public List<Transferencia> listarTransferenciasPorEstado(String estado) {
		return transferenciaRepository.findByEstado(estado);
	}

	@Override
	public List<Transferencia> listartransferenciasPorFecha(LocalDateTime inicio, LocalDateTime fin) {
		return transferenciaRepository.findByFechaBetween(inicio, fin);
	}

	@Override
	public List<Transferencia> listarTransferenciasPorClienteYEstado(Long idcliente, String estado) {
		return transferenciaRepository.listarPorClienteYEstado(idcliente, estado);
	}
	
}