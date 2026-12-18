package com.cibertec.app.controller;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import org.springframework.core.io.ClassPathResource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cibertec.app.entity.Cliente;
import com.cibertec.app.entity.Transferencia;
import com.cibertec.app.service.CuentaService;
import com.cibertec.app.service.ReporteService;
import com.cibertec.app.service.TransferenciaService;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

	
	private static final String TRANSFERENCIA_FALLIDA = "Fallida";

	private final ReporteService reporteService;
	private final CuentaService cuentaService;
	private final TransferenciaService transferenciaService;

	public ReporteController(ReporteService reporteService, CuentaService cuentaService,
			TransferenciaService transferenciaService) {
		this.reporteService = reporteService;
		this.cuentaService = cuentaService;
		this.transferenciaService = transferenciaService;
	}

	
	@GetMapping("/cliente/{idCliente}/cuentas")
	public ResponseEntity<byte[]> misCuentas(@PathVariable Long idCliente,
			@RequestParam(defaultValue = "ver") String modo) throws Exception {
		return pdf("Reporte_Mis_Cuentas.jrxml", "Mis_Cuentas", paramsCliente(idCliente), modo);
	}

	@GetMapping("/cliente/{idCliente}/movimientos")
	public ResponseEntity<byte[]> misMovimientos(@PathVariable Long idCliente,
			@RequestParam(defaultValue = "0") Long idCuenta,
			@RequestParam(defaultValue = "ver") String modo) throws Exception {

		if (idCuenta != 0) {
			boolean esSuya = cuentaService.buscarPorId(idCuenta)
					.filter(c -> c.getCliente().getIdcliente().equals(idCliente))
					.isPresent();
			if (!esSuya) {
				return error(HttpStatus.NOT_FOUND, "Cuenta no encontrada");
			}
		}
		Map<String, Object> parametros = paramsCliente(idCliente);
		parametros.put("idCuenta", idCuenta);
		return pdf("Reporte_Movimientos.jrxml", "Historial_Movimientos", parametros, modo);
	}

	@GetMapping("/cliente/{idCliente}/beneficiarios")
	public ResponseEntity<byte[]> misBeneficiarios(@PathVariable Long idCliente,
			@RequestParam(defaultValue = "ver") String modo) throws Exception {
		return pdf("Reporte_Beneficiarios.jrxml", "Mis_Beneficiarios", paramsCliente(idCliente), modo);
	}

	@GetMapping("/comprobante/{idTransferencia}/cliente/{idCliente}")
	public ResponseEntity<byte[]> comprobante(@PathVariable Long idTransferencia, @PathVariable Long idCliente,
			@RequestParam(defaultValue = "ver") String modo) throws Exception {

		Transferencia t = transferenciaService.buscarTransferenciaById(idTransferencia);
		if (t == null || !esVisibleParaCliente(t, idCliente)) {
			return error(HttpStatus.NOT_FOUND, "Transferencia no encontrada");
		}
		Map<String, Object> parametros = new HashMap<>();
		parametros.put("idTransferencia", idTransferencia);
		return pdf("Comprobante_Transferencia.jrxml", "Comprobante_" + t.getCodigo_transferencia(), parametros, modo);
	}

	

	@GetMapping("/admin/clientes")
	public ResponseEntity<byte[]> clientesAdmin(@RequestParam(defaultValue = "ver") String modo) throws Exception {
		return pdf("Reporte_Clientes_Admin.jrxml", "Clientes_NovaWallet", new HashMap<>(), modo);
	}

	
	@GetMapping("/admin/cuentas")
	public ResponseEntity<byte[]> cuentasAdmin(@RequestParam(defaultValue = "") String estado,
			@RequestParam(defaultValue = "ver") String modo) throws Exception {
		Map<String, Object> parametros = new HashMap<>();
		parametros.put("estado", estado.trim());
		return pdf("Reporte_Cuentas_Admin.jrxml", "Cuentas_NovaWallet", parametros, modo);
	}

	@GetMapping("/admin/transferencias")
	public ResponseEntity<byte[]> transferenciasAdmin(@RequestParam(defaultValue = "") String estado,
			@RequestParam(defaultValue = "") String cliente,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
			@RequestParam(defaultValue = "ver") String modo) throws Exception {

		if (desde != null && hasta != null && desde.isAfter(hasta)) {
			return error(HttpStatus.BAD_REQUEST, "La fecha inicial no puede ser posterior a la fecha final");
		}
		Map<String, Object> parametros = new HashMap<>();
		parametros.put("estado", estado.trim());
		parametros.put("cliente", cliente.trim());
		parametros.put("desde", desde != null ? desde.toString() : "1900-01-01");
		parametros.put("hasta", hasta != null ? hasta.toString() : "2999-12-31");
		return pdf("Reporte_Transferencias_Admin.jrxml", "Transferencias_NovaWallet", parametros, modo);
	}

	@GetMapping("/admin/movimientos")
	public ResponseEntity<byte[]> movimientosAdmin(@RequestParam(defaultValue = "0") Long idCliente,
			@RequestParam(defaultValue = "ver") String modo) throws Exception {
		Map<String, Object> parametros = new HashMap<>();
		parametros.put("idCliente", idCliente);
		parametros.put("idCuenta", 0L);
		if (idCliente != 0) {
			Cliente c = cuentaService.obtenerTitular(idCliente);
			parametros.put("nombreCliente", c.getNombres() + " " + c.getApellidos());
			parametros.put("dniCliente", c.getDni());
		}
		return pdf("Reporte_Movimientos.jrxml", "Movimientos_NovaWallet", parametros, modo);
	}

	@GetMapping("/admin/comprobante/{idTransferencia}")
	public ResponseEntity<byte[]> comprobanteAdmin(@PathVariable Long idTransferencia,
			@RequestParam(defaultValue = "ver") String modo) throws Exception {

		Transferencia t = transferenciaService.buscarTransferenciaById(idTransferencia);
		if (t == null) {
			return error(HttpStatus.NOT_FOUND, "Transferencia no encontrada");
		}
		Map<String, Object> parametros = new HashMap<>();
		parametros.put("idTransferencia", idTransferencia);
		return pdf("Comprobante_Transferencia.jrxml", "Comprobante_" + t.getCodigo_transferencia(), parametros, modo);
	}

	private Map<String, Object> paramsCliente(Long idCliente) {
		Cliente c = cuentaService.obtenerTitular(idCliente);
		Map<String, Object> parametros = new HashMap<>();
		parametros.put("idCliente", idCliente);
		parametros.put("nombreCliente", c.getNombres() + " " + c.getApellidos());
		parametros.put("dniCliente", c.getDni());
		return parametros;
	}

	private boolean esVisibleParaCliente(Transferencia t, Long idCliente) {
		boolean esOrigen = t.getCuentaOrigen().getCliente().getIdcliente().equals(idCliente);
		if (esOrigen) {
			return true;
		}
		boolean esDestino = t.getCuentaDestino().getCliente().getIdcliente().equals(idCliente);
		return esDestino && !TRANSFERENCIA_FALLIDA.equals(t.getEstado());
	}

	private ResponseEntity<byte[]> pdf(String jrxml, String nombreArchivo, Map<String, Object> parametros,
			String modo) throws Exception {

		try (InputStream logo = new ClassPathResource("static/images/logo.png").getInputStream()) {
			parametros.put("logo", logo);
			byte[] pdf = reporteService.generarReporte(jrxml, parametros);

			String disposition = "descargar".equalsIgnoreCase(modo) ? "attachment" : "inline";
			return ResponseEntity.ok()
					.header(HttpHeaders.CONTENT_DISPOSITION, disposition + "; filename=" + nombreArchivo + ".pdf")
					.contentType(MediaType.APPLICATION_PDF)
					.body(pdf);
		}
	}

	private ResponseEntity<byte[]> error(HttpStatus status, String mensaje) {
		return ResponseEntity.status(status)
				.contentType(MediaType.parseMediaType("text/plain;charset=UTF-8"))
				.body(mensaje.getBytes(StandardCharsets.UTF_8));
	}

}

