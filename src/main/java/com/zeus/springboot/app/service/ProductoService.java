package com.zeus.springboot.app.service;

import com.zeus.springboot.app.model.Producto;

import java.util.List;

public interface ProductoService {
	List<Producto> listar();
	List<Producto> listarStockBajo();
	Producto obtener(Long id);
	Producto crear(Producto producto);
	Producto actualizar(Long id, Producto producto);
	void eliminar(Long id);
}
