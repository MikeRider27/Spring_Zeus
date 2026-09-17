package com.zeus.springboot.app.service;

import com.zeus.springboot.app.model.Proveedor;

import java.util.List;

public interface ProveedorService {
	List<Proveedor> listar();
	Proveedor obtener(Long id);
	Proveedor crear(Proveedor proveedor);
	Proveedor actualizar(Long id, Proveedor proveedor);
	void eliminar(Long id);
}
