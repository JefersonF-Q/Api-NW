package com.cibertec.app.service;

import java.util.List;

import com.cibertec.app.entity.Beneficiario;

public interface BeneficiarioService {
	
	public List<Beneficiario> listarPorIdCliente(Long idCliente);
	
	public Beneficiario buscarPorId(Long idBeneficiario);
	
	public Beneficiario registrar(Long idCliente, String numeroCuenta, String alias);
	
	public List<Beneficiario> listarPorDni(String dni);
	
	public Beneficiario actualizarAlias(Long idBeneficiario, String alias);
	
	public void eliminar(Long idBeneficiario);

}
