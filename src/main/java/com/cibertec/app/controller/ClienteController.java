
package com.cibertec.app.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.app.entity.Cliente;
import com.cibertec.app.service.ClienteService;
import com.cibertec.app.service.RolService;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;
    private final RolService rolService;

    @GetMapping("/admin")
    public ResponseEntity<?> listarClientesAdmin(
            @RequestParam(required = false) String buscar) {

        List<Cliente> clientes = service.listarSoloClientes().stream()
                .filter(c -> buscar == null || buscar.isBlank() || coincide(c, buscar))
                .toList();

        return ResponseEntity.ok(clientes);
    }

    @PostMapping("/registro")
    public ResponseEntity<?> saveCliente(@RequestBody Cliente cliente) {

        if (cliente.getNombres() == null || cliente.getNombres().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Ingresa tus nombres"));
        }

        if (cliente.getApellidos() == null || cliente.getApellidos().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Ingresa tus apellidos"));
        }

        if (cliente.getDni() == null || !cliente.getDni().matches("\\d{8}")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El DNI debe tener 8 dígitos"));
        }

        if (cliente.getCorreo() == null || cliente.getCorreo().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Ingresa un correo electrónico"));
        }

        if (cliente.getClave() == null || cliente.getClave().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Ingresa una contraseña"));
        }

        if (service.existeDni(cliente.getDni())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El DNI ya está registrado"));
        }

        if (service.existeCorreo(cliente.getCorreo())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "El correo ya está registrado"));
        }

        cliente.setIdcliente(null);
        cliente.setRol(rolService.buscarById(1L));

        service.guardarCliente(cliente);

        return ResponseEntity.ok(
                Map.of("mensaje", "Cliente registrado correctamente"));
    }

    @GetMapping("/{idCliente}")
    public ResponseEntity<?> mostrarPanel(@PathVariable Long idCliente) {

        try {
            Cliente cliente = service.buscarClienteById(idCliente);
            return ResponseEntity.ok(cliente);

        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private boolean coincide(Cliente c, String texto) {

        String buscado = texto.trim().toLowerCase();

        String datos = (c.getDni() + " " + c.getNombres() + " " +
                c.getApellidos()).toLowerCase();

        return datos.contains(buscado);
    }
}
