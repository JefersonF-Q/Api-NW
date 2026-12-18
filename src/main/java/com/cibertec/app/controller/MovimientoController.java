
package com.cibertec.app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.app.config.AuthFilter;
import com.cibertec.app.entity.Movimiento;
import com.cibertec.app.service.MovimientoService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/movimientos")
public class MovimientoController {

    private final MovimientoService movimientoService;

    public MovimientoController(MovimientoService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<?> historialPorCliente(@PathVariable Long idCliente) {

        return ResponseEntity.ok(
                movimientoService.historialPorCliente(idCliente));
    }

    @GetMapping("/cuenta/{idCuenta}")
    public ResponseEntity<?> historialDeCuenta(
            @PathVariable Long idCuenta,
            HttpSession session) {

        List<Movimiento> movimientos = soloDelUsuario(
                movimientoService.historialDeCuenta(idCuenta), session);

        return ResponseEntity.ok(movimientos);
    }

    @GetMapping("/transferencia/{idTransferencia}")
    public ResponseEntity<?> porTransferencia(
            @PathVariable Long idTransferencia,
            HttpSession session) {

        List<Movimiento> movimientos = soloDelUsuario(
                movimientoService.porTransferencia(idTransferencia), session);

        return ResponseEntity.ok(movimientos);
    }

    private List<Movimiento> soloDelUsuario(
            List<Movimiento> movimientos, HttpSession session) {

        if (Boolean.TRUE.equals(
                session.getAttribute(AuthFilter.SESION_ADMIN))) {
            return movimientos;
        }

        Long idSesion = (Long) session.getAttribute(AuthFilter.SESION_ID);

        return movimientos.stream()
                .filter(m -> m.getCuenta().getCliente().getIdcliente()
                        .equals(idSesion))
                .toList();
    }
}
