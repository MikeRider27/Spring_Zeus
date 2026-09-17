package com.zeus.springboot.app.controller;

import com.zeus.springboot.app.dto.CompraRequest;
import com.zeus.springboot.app.model.Compra;
import com.zeus.springboot.app.service.CompraService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compras")
public class CompraController {

	private final CompraService compraService;

	public CompraController(CompraService compraService) {
		this.compraService = compraService;
	}

	@GetMapping
	public List<Compra> listar() {
		return compraService.listar();
	}

	@GetMapping("/{id}")
	public Compra obtener(@PathVariable Long id) {
		return compraService.obtener(id);
	}

	@PostMapping
	public ResponseEntity<Compra> crear(@Valid @RequestBody CompraRequest request, Authentication authentication) {
		return ResponseEntity.ok(compraService.crear(request, authentication.getName()));
	}

	@PostMapping("/{id}/anular")
	public Compra anular(@PathVariable Long id) {
		return compraService.anular(id);
	}
}
