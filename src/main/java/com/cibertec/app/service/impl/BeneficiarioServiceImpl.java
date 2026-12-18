package com.cibertec.app.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cibertec.app.entity.Beneficiario;
import com.cibertec.app.entity.Cliente;
import com.cibertec.app.entity.Cuenta;
import com.cibertec.app.repository.BeneficiarioRepository;
import com.cibertec.app.repository.ClienteRepository;
import com.cibertec.app.repository.CuentaRepository;
import com.cibertec.app.service.BeneficiarioService;

@Service
public class BeneficiarioServiceImpl implements BeneficiarioService {

	private static final String CUENTA_ACTIVA = "Activa";

	private final BeneficiarioRepository beneficiarioRepository;
	private final ClienteRepository clienteRepository;
	private final CuentaRepository cuentaRepository;

	public BeneficiarioServiceImpl(BeneficiarioRepository beneficiarioRepository,
			ClienteRepository clienteRepository, CuentaRepository cuentaRepository) {
		this.beneficiarioRepository = beneficiarioRepository;
		this.clienteRepository = clienteRepository;
		this.cuentaRepository = cuentaRepository;
	}

	@Override
	public Beneficiario registrar(Long idCliente, String numeroCuenta, String alias) {

		if (numeroCuenta == null || numeroCuenta.isBlank()) {
			throw new RuntimeException("Ingresa el número de cuenta del beneficiario");
		}
		if (alias == null || alias.isBlank()) {
			throw new RuntimeException("Ingresa un alias para el beneficiario");
		}

		Cliente cliente = clienteRepository.findById(idCliente).orElse(null);
		if (cliente == null) {
			throw new RuntimeException("Cliente no encontrado");
		}

		Cuenta cuenta = cuentaRepository.findByNumeroCuenta(numeroCuenta.trim()).orElse(null);
		if (cuenta == null) {
			throw new RuntimeException("La cuenta no existe");
		}
		if (!CUENTA_ACTIVA.equals(cuenta.getEstado())) {
			throw new RuntimeException("La cuenta no está activa");
		}
		if (cuenta.getCliente().getIdcliente().equals(idCliente)) {
			throw new RuntimeException("No puedes agregar tu propia cuenta como beneficiario");
		}

		for (Beneficiario b : listarPorIdCliente(idCliente)) {
			if (b.getCuenta().getIdcuenta().equals(cuenta.getIdcuenta())) {
				throw new RuntimeException("Esa cuenta ya está en tus beneficiarios");
			}
		}

		Beneficiario beneficiario = new Beneficiario();
		beneficiario.setCliente(cliente);
		beneficiario.setCuenta(cuenta);
		beneficiario.setAlias(alias.trim());
		return beneficiarioRepository.save(beneficiario);
	}

	@Override
	public List<Beneficiario> listarPorIdCliente(Long idCliente) {
		List<Beneficiario> resultado = new ArrayList<>();
		for (Beneficiario b : beneficiarioRepository.findAll()) {
			if (b.getCliente().getIdcliente().equals(idCliente)) {
				resultado.add(b);
			}
		}
		return resultado;
	}

	@Override
	public List<Beneficiario> listarPorDni(String dni) {
		List<Beneficiario> resultado = new ArrayList<>();
		for (Beneficiario b : beneficiarioRepository.findAll()) {
			if (b.getCliente().getDni().equals(dni)) {
				resultado.add(b);
			}
		}
		return resultado;
	}

	@Override
	public Beneficiario buscarPorId(Long idBeneficiario) {
		return beneficiarioRepository.findById(idBeneficiario).orElse(null);
	}

	@Override
	public Beneficiario actualizarAlias(Long idBeneficiario, String alias) {
		if (alias == null || alias.isBlank()) {
			throw new RuntimeException("Ingresa un alias para el beneficiario");
		}
		Beneficiario b = buscarPorId(idBeneficiario);
		if (b == null) {
			throw new RuntimeException("Beneficiario no encontrado");
		}
		b.setAlias(alias.trim());
		return beneficiarioRepository.save(b);
	}

	@Override
	public void eliminar(Long idBeneficiario) {
		if (buscarPorId(idBeneficiario) == null) {
			throw new RuntimeException("Beneficiario no encontrado");
		}
		beneficiarioRepository.deleteById(idBeneficiario);
	}
}