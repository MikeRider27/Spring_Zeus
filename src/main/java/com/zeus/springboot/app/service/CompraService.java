package com.zeus.springboot.app.service;

import com.zeus.springboot.app.dto.CompraRequest;
import com.zeus.springboot.app.model.Compra;

import java.util.List;

public interface CompraService {
	List<Compra> listar();
	Compra obtener(Long id);
	Compra crear(CompraRequest request, String username);
	Compra anular(Long id);
}
