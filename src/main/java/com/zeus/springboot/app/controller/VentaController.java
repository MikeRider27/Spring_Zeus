package com.zeus.springboot.app.controller;

import com.zeus.springboot.app.dto.VentaRequest;
import com.zeus.springboot.app.model.Venta;
import com.zeus.springboot.app.service.VentaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ventas")
public class VentaController {

	private final VentaService ventaService;

	public VentaController(VentaService ventaService) {
		this.ventaService = ventaService;
	}

	@GetMapping
	public List<Venta> listar() {
		return ventaService.listar();
	}

	@GetMapping("/{id}")
	public Venta obtener(@PathVariable Long id) {
		return ventaService.obtener(id);
	}

	@PostMapping
	public ResponseEntity<Venta> crear(@Valid @RequestBody VentaRequest request, Authentication authentication) {
		return ResponseEntity.ok(ventaService.crear(request, authentication.getName()));
	}

	@PostMapping("/{id}/anular")
	public Venta anular(@PathVariable Long id) {
		return ventaService.anular(id);
	}
}
