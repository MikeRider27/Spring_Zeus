package com.zeus.springboot.app.controller;

import com.zeus.springboot.app.model.Categoria;
import com.zeus.springboot.app.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

	private final CategoriaService categoriaService;

	public CategoriaController(CategoriaService categoriaService) {
		this.categoriaService = categoriaService;
	}

	@GetMapping
	public List<Categoria> listar() {
		return categoriaService.listar();
	}

	@GetMapping("/{id}")
	public Categoria obtener(@PathVariable Long id) {
		return categoriaService.obtener(id);
	}

	@PostMapping
	public ResponseEntity<Categoria> crear(@Valid @RequestBody Categoria categoria) {
		return ResponseEntity.ok(categoriaService.crear(categoria));
	}

	@PutMapping("/{id}")
	public Categoria actualizar(@PathVariable Long id, @Valid @RequestBody Categoria categoria) {
		return categoriaService.actualizar(id, categoria);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		categoriaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
