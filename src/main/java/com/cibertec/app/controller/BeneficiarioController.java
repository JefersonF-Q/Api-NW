
package com.cibertec.app.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.app.entity.Beneficiario;
import com.cibertec.app.service.BeneficiarioService;

@RestController
@RequestMapping("/api/beneficiarios")
public class BeneficiarioController {

    private final BeneficiarioService beneficiarioService;

    public BeneficiarioController(BeneficiarioService beneficiarioService) {
        this.beneficiarioService = beneficiarioService;
    }

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<?> listarBeneficiarios(@PathVariable Long idCliente) {
        return ResponseEntity.ok(
                beneficiarioService.listarPorIdCliente(idCliente));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> buscarBeneficiario(@PathVariable Long id) {
        Beneficiario beneficiario = beneficiarioService.buscarPorId(id);

        if (beneficiario == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(beneficiario);
    }

    @PostMapping
    public ResponseEntity<?> registrarBeneficiario(
            @RequestBody Map<String, String> datos) {
        try {
            beneficiarioService.registrar(
                    Long.valueOf(datos.get("idCliente")),
                    datos.get("numeroCuenta"),
                    datos.get("alias")
            );

            return ResponseEntity.ok(
                    Map.of("mensaje", "Beneficiario registrado correctamente"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarBeneficiario(
            @PathVariable Long id,
            @RequestBody Map<String, String> datos) {
        try {
            beneficiarioService.actualizarAlias(id, datos.get("alias"));

            return ResponseEntity.ok(
                    Map.of("mensaje", "Alias actualizado correctamente"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarBeneficiario(@PathVariable Long id) {
        try {
            beneficiarioService.eliminar(id);

            return ResponseEntity.ok(
                    Map.of("mensaje", "Beneficiario eliminado"));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
