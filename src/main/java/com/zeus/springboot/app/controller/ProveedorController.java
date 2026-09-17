package com.zeus.springboot.app.controller;

import com.zeus.springboot.app.model.Proveedor;
import com.zeus.springboot.app.service.ProveedorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/proveedores")
public class ProveedorController {

	private final ProveedorService proveedorService;

	public ProveedorController(ProveedorService proveedorService) {
		this.proveedorService = proveedorService;
	}

	@GetMapping
	public List<Proveedor> listar() {
		return proveedorService.listar();
	}

	@GetMapping("/{id}")
	public Proveedor obtener(@PathVariable Long id) {
		return proveedorService.obtener(id);
	}

	@PostMapping
	public ResponseEntity<Proveedor> crear(@Valid @RequestBody Proveedor proveedor) {
		return ResponseEntity.ok(proveedorService.crear(proveedor));
	}

	@PutMapping("/{id}")
	public Proveedor actualizar(@PathVariable Long id, @Valid @RequestBody Proveedor proveedor) {
		return proveedorService.actualizar(id, proveedor);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		proveedorService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
