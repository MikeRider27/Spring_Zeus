package com.zeus.springboot.app.service;

import com.zeus.springboot.app.dto.VentaRequest;
import com.zeus.springboot.app.model.Venta;

import java.util.List;

public interface VentaService {
	List<Venta> listar();
	Venta obtener(Long id);
	Venta crear(VentaRequest request, String username);
	Venta anular(Long id);
}
