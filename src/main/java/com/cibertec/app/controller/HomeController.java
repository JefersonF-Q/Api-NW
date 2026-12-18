
package com.cibertec.app.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.app.entity.Cliente;
import com.cibertec.app.repository.ClienteRepository;
import com.cibertec.app.service.CuentaService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/home")
public class HomeController {

    private final ClienteRepository clienteRepository;
    private final CuentaService cuentaService;

    @GetMapping("/cliente/{idCliente}")
    public ResponseEntity<?> homeCliente(@PathVariable Long idCliente) {

        Cliente cliente = clienteRepository.findById(idCliente).orElse(null);

        if (cliente == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(Map.of(
                "cliente", cliente,
                "cuentas", cuentaService.listarCuentasPorCliente(idCliente)
        ));
    }

    @GetMapping("/admin")
    public ResponseEntity<?> homeAdmin() {

        return ResponseEntity.ok(Map.of(
                "totalClientes", clienteRepository.count()
        ));
    }
}
