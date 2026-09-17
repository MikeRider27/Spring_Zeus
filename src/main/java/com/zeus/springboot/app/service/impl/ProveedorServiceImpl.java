package com.zeus.springboot.app.service.impl;

import com.zeus.springboot.app.exception.RecursoNoEncontradoException;
import com.zeus.springboot.app.model.Proveedor;
import com.zeus.springboot.app.repository.ProveedorRepository;
import com.zeus.springboot.app.service.ProveedorService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProveedorServiceImpl implements ProveedorService {

	private final ProveedorRepository proveedorRepository;

	public ProveedorServiceImpl(ProveedorRepository proveedorRepository) {
		this.proveedorRepository = proveedorRepository;
	}

	@Override
	public List<Proveedor> listar() {
		return proveedorRepository.findAll();
	}

	@Override
	public Proveedor obtener(Long id) {
		return proveedorRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado: " + id));
	}

	@Override
	public Proveedor crear(Proveedor proveedor) {
		proveedor.setId(null);
		return proveedorRepository.save(proveedor);
	}

	@Override
	public Proveedor actualizar(Long id, Proveedor proveedor) {
		Proveedor existente = obtener(id);
		existente.setNombre(proveedor.getNombre());
		existente.setDocumento(proveedor.getDocumento());
		existente.setTelefono(proveedor.getTelefono());
		existente.setEmail(proveedor.getEmail());
		existente.setDireccion(proveedor.getDireccion());
		existente.setActivo(proveedor.isActivo());
		return proveedorRepository.save(existente);
	}

	@Override
	public void eliminar(Long id) {
		Proveedor existente = obtener(id);
		proveedorRepository.delete(existente);
	}
}
