
package com.cibertec.app.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.cibertec.app.config.AuthFilter;
import com.cibertec.app.entity.Cliente;
import com.cibertec.app.repository.ClienteRepository;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final ClienteRepository clienteRepository;

    @PostMapping("/login")
    public ResponseEntity<?> procesarLogin(
            @RequestBody Map<String, String> datos,
            HttpSession session) {

        String correo = datos.get("correo");
        String clave = datos.get("clave");

        Cliente cliente = clienteRepository.findAll().stream()
                .filter(c -> c.getCorreo() != null
                        && c.getCorreo().equalsIgnoreCase(correo))
                .findFirst()
                .orElse(null);

        if (cliente == null || cliente.getClave() == null
                || !cliente.getClave().equals(clave)) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Correo o contraseña incorrectos"));
        }

        session.setAttribute(AuthFilter.SESION_ID, cliente.getIdcliente());

        String nombreRol = cliente.getRol() != null
                ? cliente.getRol().getDescripcion() : "";

        if ("ADMIN".equalsIgnoreCase(nombreRol)
                || "Administrador".equalsIgnoreCase(nombreRol)) {

            session.setAttribute(AuthFilter.SESION_ADMIN, true);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Bienvenido al Panel de Administración, "
                            + cliente.getNombres(),
                    "idCliente", cliente.getIdcliente(),
                    "nombres", cliente.getNombres(),
                    "rol", nombreRol,
                    "destino", "/admin/home"
            ));
        }

        session.setAttribute(AuthFilter.SESION_ADMIN, false);

        return ResponseEntity.ok(Map.of(
                "mensaje", "¡Bienvenido de nuevo, " + cliente.getNombres() + "!",
                "idCliente", cliente.getIdcliente(),
                "nombres", cliente.getNombres(),
                "rol", nombreRol,
                "destino", "/cliente/home/" + cliente.getIdcliente()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("mensaje", "Has cerrado sesión correctamente"));
    }
}
