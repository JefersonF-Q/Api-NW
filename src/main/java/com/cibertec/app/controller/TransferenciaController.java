
package com.cibertec.app.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.app.entity.Cliente;
import com.cibertec.app.entity.Cuenta;
import com.cibertec.app.entity.Transferencia;
import com.cibertec.app.service.CuentaService;
import com.cibertec.app.service.TransferenciaService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/transferencias")
public class TransferenciaController {

    private static final String CUENTA_ACTIVA = "Activa";
    private static final String TRANSFERENCIA_FALLIDA = "Fallida";

    private static final Comparator<Transferencia> MAS_RECIENTES_PRIMERO =
            Comparator.comparing(
                    Transferencia::getFecha,
                    Comparator.nullsLast(Comparator.reverseOrder()));

    private final TransferenciaService transferenciaService;
    private final CuentaService cuentaService;

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<?> listarPorCliente(
            @PathVariable Long idCliente,
            @RequestParam(required = false) String estado) {

        List<Transferencia> base = tiene(estado)
                ? transferenciaService.listarTransferenciasPorClienteYEstado(idCliente, estado)
                : transferenciaService.listarTransferenciasPorCliente(idCliente);

        List<Transferencia> transferencias = base.stream()
                .filter(t -> esVisibleParaCliente(t, idCliente))
                .toList();

        return ResponseEntity.ok(transferencias);
    }

    @GetMapping("/nueva/{idCliente}")
    public ResponseEntity<?> formularioTransferencia(@PathVariable Long idCliente) {

        List<Cuenta> cuentasActivas = cuentaService.listarCuentasPorCliente(idCliente).stream()
                .filter(c -> CUENTA_ACTIVA.equals(c.getEstado()))
                .toList();

        return ResponseEntity.ok(Map.of(
                "cuentas", cuentasActivas,
                "idCliente", idCliente
        ));
    }

    @PostMapping("/realizar/{idCliente}")
    public ResponseEntity<?> realizarTransferencia(
            @PathVariable Long idCliente,
            @RequestBody Map<String, String> datos) {

        try {
            Long idCuentaOrigen = Long.valueOf(datos.get("idCuentaOrigen"));
            String numeroCuentaDestino = datos.get("numeroCuentaDestino");
            BigDecimal monto = new BigDecimal(datos.get("monto"));

            Cuenta origen = cuentaService.buscarPorId(idCuentaOrigen)
                    .filter(c -> c.getCliente().getIdcliente().equals(idCliente))
                    .orElseThrow(() ->
                            new RuntimeException("La cuenta de origen no es válida"));

            Cuenta destino = new Cuenta();
            destino.setNumero_cuenta(numeroCuentaDestino);

            Transferencia solicitud = new Transferencia();
            solicitud.setCuentaOrigen(origen);
            solicitud.setCuentaDestino(destino);
            solicitud.setMonto(monto);

            Transferencia realizada =
                    transferenciaService.realizarTransferencia(solicitud);

            if (TRANSFERENCIA_FALLIDA.equals(realizada.getEstado())) {
                Map<String, Object> respuesta = new HashMap<>();
                respuesta.put("error", realizada.getMotivo());
                respuesta.put("transferencia", realizada);

                return ResponseEntity.badRequest().body(respuesta);
            }

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Transferencia realizada correctamente",
                    "transferencia", realizada
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage() != null
                            ? e.getMessage() : "No se pudo realizar la transferencia"));
        }
    }

    @GetMapping("/{idTransferencia}/cliente/{idCliente}")
    public ResponseEntity<?> detalle(
            @PathVariable Long idTransferencia,
            @PathVariable Long idCliente) {

        Transferencia transferencia =
                transferenciaService.buscarTransferenciaById(idTransferencia);

        if (transferencia == null
                || !esVisibleParaCliente(transferencia, idCliente)) {

            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "transferencia", transferencia,
                "idCliente", idCliente,
                "enviada", esOrigen(transferencia, idCliente)
        ));
    }

    @GetMapping("/admin/todas")
    public ResponseEntity<?> listarTodas(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String cliente,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {

        List<Transferencia> resultado = List.of();

        String errorFechas = validarFechas(desde, hasta);

        if (errorFechas != null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", errorFechas));
        }

        List<Transferencia> base;

        if (desde != null) {
            base = transferenciaService.listartransferenciasPorFecha(
                    desde.atStartOfDay(), hasta.atTime(23, 59, 59));
        } else if (tiene(estado)) {
            base = transferenciaService.listarTransferenciasPorEstado(estado);
        } else {
            base = transferenciaService.listarTodasTransferencias();
        }

        resultado = base.stream()
                .filter(t -> !tiene(estado) || estado.equals(t.getEstado()))
                .filter(t -> !tiene(cliente) || coincideCliente(t, cliente))
                .sorted(MAS_RECIENTES_PRIMERO)
                .toList();

        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/admin/fallidas")
    public ResponseEntity<?> listarFallidas() {
        return listarTodas(TRANSFERENCIA_FALLIDA, null, null, null);
    }

    private boolean tiene(String texto) {
        return texto != null && !texto.isBlank();
    }

    private String validarFechas(LocalDate desde, LocalDate hasta) {

        if ((desde == null) != (hasta == null)) {
            return "Para filtrar por fechas indica la fecha inicial y la final";
        }

        if (desde != null && desde.isAfter(hasta)) {
            return "La fecha inicial no puede ser posterior a la fecha final";
        }

        return null;
    }

    private boolean esOrigen(Transferencia t, Long idCliente) {
        return t.getCuentaOrigen().getCliente().getIdcliente().equals(idCliente);
    }

    private boolean esDestino(Transferencia t, Long idCliente) {
        return t.getCuentaDestino().getCliente().getIdcliente().equals(idCliente);
    }

    private boolean esVisibleParaCliente(Transferencia t, Long idCliente) {

        if (esOrigen(t, idCliente)) {
            return true;
        }

        return esDestino(t, idCliente)
                && !TRANSFERENCIA_FALLIDA.equals(t.getEstado());
    }

    private boolean coincideCliente(Transferencia t, String texto) {

        String buscado = texto.trim().toLowerCase();

        return datosDe(t.getCuentaOrigen().getCliente()).contains(buscado)
                || datosDe(t.getCuentaDestino().getCliente()).contains(buscado);
    }

    private String datosDe(Cliente c) {
        return (c.getDni() + " " + c.getNombres() + " "
                + c.getApellidos()).toLowerCase();
    }
}
