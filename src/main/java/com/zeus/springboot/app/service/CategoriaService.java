package com.zeus.springboot.app.service;

import com.zeus.springboot.app.model.Categoria;

import java.util.List;

public interface CategoriaService {
	List<Categoria> listar();
	Categoria obtener(Long id);
	Categoria crear(Categoria categoria);
	Categoria actualizar(Long id, Categoria categoria);
	void eliminar(Long id);
}
