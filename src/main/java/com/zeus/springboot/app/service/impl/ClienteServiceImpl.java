package com.zeus.springboot.app.service.impl;

import com.zeus.springboot.app.exception.RecursoNoEncontradoException;
import com.zeus.springboot.app.model.Cliente;
import com.zeus.springboot.app.repository.ClienteRepository;
import com.zeus.springboot.app.service.ClienteService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ClienteServiceImpl implements ClienteService {

	private final ClienteRepository clienteRepository;

	public ClienteServiceImpl(ClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	@Override
	public List<Cliente> listar() {
		return clienteRepository.findAll();
	}

	@Override
	public Cliente obtener(Long id) {
		return clienteRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado: " + id));
	}

	@Override
	public Cliente crear(Cliente cliente) {
		cliente.setId(null);
		return clienteRepository.save(cliente);
	}

	@Override
	public Cliente actualizar(Long id, Cliente cliente) {
		Cliente existente = obtener(id);
		existente.setNombre(cliente.getNombre());
		existente.setDocumento(cliente.getDocumento());
		existente.setTelefono(cliente.getTelefono());
		existente.setEmail(cliente.getEmail());
		existente.setDireccion(cliente.getDireccion());
		existente.setActivo(cliente.isActivo());
		return clienteRepository.save(existente);
	}

	@Override
	public void eliminar(Long id) {
		Cliente existente = obtener(id);
		clienteRepository.delete(existente);
	}
}
