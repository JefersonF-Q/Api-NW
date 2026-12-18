package com.cibertec.app.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cibertec.app.entity.Cliente;
import com.cibertec.app.repository.ClienteRepository;
import com.cibertec.app.service.ClienteService;

@Service
public class ClienteServiceImpl implements ClienteService {

	@Autowired
	ClienteRepository clienteRepository;

	@Override
	public Cliente guardarCliente(Cliente cliente) {
		return clienteRepository.save(cliente);
	}

	@Override
	public List<Cliente> listarTodosCliente() {
		return clienteRepository.findAll();
	}
	
	@Override
	public List<Cliente> listarSoloClientes() {
	    return clienteRepository.listarSoloClientes();
	}

	@Override
	public Cliente actualizarCliente(Cliente cliente) {
		return clienteRepository.save(cliente);
	}

	@Override
	public void eliminarClienteById(Long id) {
		clienteRepository.deleteById(id);
	}

	@Override
	public Cliente buscarClienteById(Long id) {
		return clienteRepository.findById(id).get();
	}

	@Override
	public Cliente buscarClienteByDni(String dni) {
		return clienteRepository.findByDni(dni);
	}

	@Override
	public boolean existeDni(String dni) {
		return clienteRepository.existsByDni(dni);
	}

	@Override
	public boolean existeCorreo(String correo) {
		return clienteRepository.existsByCorreo(correo);
	}

}