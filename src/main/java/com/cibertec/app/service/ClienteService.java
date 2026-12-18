package com.cibertec.app.service;

import java.util.List;

import com.cibertec.app.entity.Cliente;

public interface ClienteService {

	public Cliente guardarCliente(Cliente cliente);

	public List<Cliente> listarTodosCliente();
	
	public List<Cliente> listarSoloClientes();

	public Cliente actualizarCliente(Cliente cliente);

	public void eliminarClienteById(Long id);

	public Cliente buscarClienteById(Long id);

	public Cliente buscarClienteByDni(String dni);

	public boolean existeDni(String dni);

	public boolean existeCorreo(String correo);

}