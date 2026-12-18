package com.cibertec.app.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cibertec.app.entity.Cliente;
import com.cibertec.app.entity.Cuenta;
import com.cibertec.app.repository.ClienteRepository;
import com.cibertec.app.repository.CuentaRepository;
import com.cibertec.app.service.CuentaService;

@Service
public class CuentaServiceImpl implements CuentaService {

    private static final String ACTIVA = "Activa";
    private static final String BLOQUEADA = "Bloqueada";

    private static final int MAX_CUENTAS_POR_CLIENTE = 3;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Override
    @Transactional
    public Cuenta abrirCuentaDigital(Long idCliente) {
        Cliente cliente = clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + idCliente));

        if (contarCuentasPorCliente(idCliente) >= MAX_CUENTAS_POR_CLIENTE) {
            throw new RuntimeException(
                    "Has alcanzado el máximo de " + MAX_CUENTAS_POR_CLIENTE + " cuentas permitidas");
        }

        Cuenta cuenta = new Cuenta();
        cuenta.setCliente(cliente);
        cuenta.setNumero_cuenta(generarNumeroCuenta());
        cuenta.setSaldo(BigDecimal.ZERO);
        cuenta.setEstado(ACTIVA);
        return cuentaRepository.save(cuenta);
    }

    private String generarNumeroCuenta() {
        String numero;
        do {
            long aleatorio = ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L);
            numero = "109" + aleatorio;
        } while (cuentaRepository.existsByNumeroCuenta(numero));
        return numero;
    }

    @Override
    @Transactional(readOnly = true)
    public Cliente obtenerTitular(Long idCliente) {
        return clienteRepository.findById(idCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado con ID: " + idCliente));
    }

    @Override
    @Transactional(readOnly = true)
    public int contarCuentasPorCliente(Long idCliente) {
        return cuentaRepository.findByClienteIdcliente(idCliente).size();
    }

    @Override
    public int getMaxCuentasPorCliente() {
        return MAX_CUENTAS_POR_CLIENTE;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cuenta> listarCuentasPorCliente(Long idCliente) {
        return cuentaRepository.findByClienteIdcliente(idCliente);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cuenta> buscarPorId(Long idCuenta) {
        return cuentaRepository.findById(idCuenta);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cuenta> buscarPorNumeroCuenta(String numeroCuenta) {
        return cuentaRepository.findByNumeroCuenta(numeroCuenta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cuenta> listarTodasLasCuentas() {
        return cuentaRepository.findAll();
    }

    @Override
    @Transactional
    public Cuenta cambiarEstadoCuenta(Long idCuenta, String nuevoEstado) {
        // Solo se permiten los dos estados definidos
        if (!ACTIVA.equals(nuevoEstado) && !BLOQUEADA.equals(nuevoEstado)) {
            throw new IllegalArgumentException("Estado no válido: " + nuevoEstado);
        }

        Cuenta cuenta = cuentaRepository.findById(idCuenta)
                .orElseThrow(() -> new RuntimeException("Cuenta bancaria no encontrada: " + idCuenta));

        cuenta.setEstado(nuevoEstado);
        return cuentaRepository.save(cuenta);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Cuenta> listarCuentasPorEstado(String estado) {
        return cuentaRepository.findByEstado(estado);
    }
}