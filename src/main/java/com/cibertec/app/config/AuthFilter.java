
package com.cibertec.app.config;

import java.io.IOException;
import java.util.Set;

import org.springframework.stereotype.Component;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class AuthFilter implements Filter {

    public static final String SESION_ID = "idClienteSesion";
    public static final String SESION_ADMIN = "esAdminSesion";

    private static final Set<String> PUBLICAS = Set.of(
            "/api/auth/login",
            "/api/auth/logout",
            "/api/clientes/registro",
            "/favicon.ico",
            "/error"
    );

    private static final Set<String> ANTES_DE_ID_CLIENTE = Set.of(
            "cliente", "abrir", "nueva", "realizar"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contexto = request.getContextPath();
        String ruta = request.getRequestURI().substring(contexto.length());

        // Permitir solicitudes CORS
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(req, res);
            return;
        }

        // Permitir rutas públicas
        if (esPublica(ruta) || ruta.startsWith("/css/")
                || ruta.startsWith("/js/") || ruta.startsWith("/images/")) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);

        Long idSesion = (session == null)
                ? null
                : (Long) session.getAttribute(SESION_ID);

        // Validar sesión
        if (idSesion == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"error\":\"Debe iniciar sesión\"}");
            return;
        }

        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");

        // Los administradores pueden acceder a todas las rutas
        if (Boolean.TRUE.equals(session.getAttribute(SESION_ADMIN))) {
            chain.doFilter(req, res);
            return;
        }

        // Bloquear rutas administrativas
        if (esRutaAdmin(ruta)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"error\":\"No tiene permisos para acceder a este recurso\"}");
            return;
        }

        // Obtener ID del cliente indicado en la ruta
        String idEnRuta = buscarIdCliente(ruta);

        // GET /api/clientes/{idCliente}
        if (idEnRuta == null && ruta.matches("/api/clientes/\\d+")) {
            idEnRuta = ruta.substring("/api/clientes/".length());
        }

        // Obtener ID enviado como parámetro
        if (idEnRuta == null) {
            idEnRuta = request.getParameter("idCliente");
        }

        // Validar que el cliente acceda únicamente a sus recursos
        if (idEnRuta != null && !idEnRuta.equals(String.valueOf(idSesion))) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"error\":\"No tiene permisos para acceder a este recurso\"}");
            return;
        }

        chain.doFilter(req, res);
    }

    private boolean esPublica(String ruta) {
        return PUBLICAS.contains(ruta);
    }

    private boolean esRutaAdmin(String ruta) {
        String[] partes = ruta.split("/");

        for (String parte : partes) {
            if ("admin".equals(parte)) {
                return true;
            }
        }

        return false;
    }

    private String buscarIdCliente(String ruta) {
        String[] partes = ruta.split("/");

        for (int i = 0; i < partes.length - 1; i++) {
            if (ANTES_DE_ID_CLIENTE.contains(partes[i])
                    && partes[i + 1].matches("\\d+")) {
                return partes[i + 1];
            }
        }

        return null;
    }
}
