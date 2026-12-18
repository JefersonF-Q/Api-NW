package com.cibertec.app.service;

import java.util.List;
import java.util.Optional;

import com.cibertec.app.entity.Cliente;
import com.cibertec.app.entity.Cuenta;

public interface CuentaService {

    Cuenta abrirCuentaDigital(Long idCliente);
    List<Cuenta> listarCuentasPorCliente(Long idCliente);
    Optional<Cuenta> buscarPorId(Long idCuenta);
    Optional<Cuenta> buscarPorNumeroCuenta(String numeroCuenta);
    
    //
    Cliente obtenerTitular(Long idCliente);
    int contarCuentasPorCliente(Long idCliente);
    int getMaxCuentasPorCliente();

    List<Cuenta> listarTodasLasCuentas();
    Cuenta cambiarEstadoCuenta(Long idCuenta, String nuevoEstado);
    List<Cuenta> listarCuentasPorEstado(String estado);
}