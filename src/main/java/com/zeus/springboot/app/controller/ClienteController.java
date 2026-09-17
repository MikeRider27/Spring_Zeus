package com.zeus.springboot.app.controller;

import com.zeus.springboot.app.model.Cliente;
import com.zeus.springboot.app.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

	private final ClienteService clienteService;

	public ClienteController(ClienteService clienteService) {
		this.clienteService = clienteService;
	}

	@GetMapping
	public List<Cliente> listar() {
		return clienteService.listar();
	}

	@GetMapping("/{id}")
	public Cliente obtener(@PathVariable Long id) {
		return clienteService.obtener(id);
	}

	@PostMapping
	public ResponseEntity<Cliente> crear(@Valid @RequestBody Cliente cliente) {
		return ResponseEntity.ok(clienteService.crear(cliente));
	}

	@PutMapping("/{id}")
	public Cliente actualizar(@PathVariable Long id, @Valid @RequestBody Cliente cliente) {
		return clienteService.actualizar(id, cliente);
	}

	@DeleteMapping("/{id}")
	@PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		clienteService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
