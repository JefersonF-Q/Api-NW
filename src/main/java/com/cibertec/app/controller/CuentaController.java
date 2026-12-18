
package com.cibertec.app.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.app.entity.Cliente;
import com.cibertec.app.entity.Cuenta;
import com.cibertec.app.service.CuentaService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/cuentas")
public class CuentaController {

    private static final String TOKEN_APERTURA = "tokenAperturaCuenta";

    private final CuentaService cuentaService;

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<?> listarCuentasPorCliente(@PathVariable Long idCliente) {

        List<Cuenta> cuentas = cuentaService.listarCuentasPorCliente(idCliente);
        int maximo = cuentaService.getMaxCuentasPorCliente();

        return ResponseEntity.ok(Map.of(
                "cuentas", cuentas,
                "idCliente", idCliente,
                "maxCuentas", maximo,
                "puedeAbrir", cuentas.size() < maximo
        ));
    }

    @GetMapping("/abrir/{idCliente}")
    public ResponseEntity<?> revisarApertura(
            @PathVariable Long idCliente,
            HttpSession session) {

        try {
            Cliente titular = cuentaService.obtenerTitular(idCliente);
            int total = cuentaService.contarCuentasPorCliente(idCliente);
            int maximo = cuentaService.getMaxCuentasPorCliente();

            if (total >= maximo) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Has alcanzado el máximo de "
                                + maximo + " cuentas permitidas"));
            }

            String token = UUID.randomUUID().toString();
            session.setAttribute(TOKEN_APERTURA, token);

            return ResponseEntity.ok(Map.of(
                    "titular", titular,
                    "idCliente", idCliente,
                    "totalCuentas", total,
                    "maxCuentas", maximo,
                    "token", token
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/abrir/{idCliente}")
    public ResponseEntity<?> confirmarApertura(
            @PathVariable Long idCliente,
            @RequestBody Map<String, Object> datos,
            HttpSession session) {

        String token = (String) datos.get("token");
        Object tokenEsperado = session.getAttribute(TOKEN_APERTURA);

        session.removeAttribute(TOKEN_APERTURA);

        if (token == null || tokenEsperado == null
                || !tokenEsperado.equals(token)) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error",
                            "La solicitud ya fue procesada o expiró. "
                            + "Revisa tus cuentas antes de intentarlo de nuevo."));
        }

        boolean aceptaTerminos =
                Boolean.TRUE.equals(datos.get("aceptaTerminos"));

        if (!aceptaTerminos) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error",
                            "Debes aceptar los términos y condiciones para continuar"));
        }

        try {
            Cuenta nueva = cuentaService.abrirCuentaDigital(idCliente);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Cuenta abierta correctamente",
                    "cuenta", nueva
            ));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/abierta/{idCuenta}/cliente/{idCliente}")
    public ResponseEntity<?> cuentaAbierta(
            @PathVariable Long idCuenta,
            @PathVariable Long idCliente) {

        Optional<Cuenta> cuenta = cuentaService.buscarPorId(idCuenta)
                .filter(c -> c.getCliente().getIdcliente().equals(idCliente));

        if (cuenta.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(cuenta.get());
    }

    @GetMapping("/admin/todas")
    public ResponseEntity<?> listarTodasLasCuentas() {
        return ResponseEntity.ok(cuentaService.listarTodasLasCuentas());
    }

    @PostMapping("/admin/estado/{idCuenta}")
    public ResponseEntity<?> cambiarEstadoCuenta(
            @PathVariable Long idCuenta,
            @RequestBody Map<String, String> datos) {

        String nuevoEstado = datos.get("nuevoEstado");

        try {
            cuentaService.cambiarEstadoCuenta(idCuenta, nuevoEstado);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Estado de la cuenta actualizado"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
