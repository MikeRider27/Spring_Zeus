package com.zeus.springboot.app.service;

import com.zeus.springboot.app.model.Cliente;

import java.util.List;

public interface ClienteService {
	List<Cliente> listar();
	Cliente obtener(Long id);
	Cliente crear(Cliente cliente);
	Cliente actualizar(Long id, Cliente cliente);
	void eliminar(Long id);
}
