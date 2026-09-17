package com.zeus.springboot.app.service.impl;

import com.zeus.springboot.app.exception.RecursoNoEncontradoException;
import com.zeus.springboot.app.model.Categoria;
import com.zeus.springboot.app.repository.CategoriaRepository;
import com.zeus.springboot.app.service.CategoriaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaServiceImpl implements CategoriaService {

	private final CategoriaRepository categoriaRepository;

	public CategoriaServiceImpl(CategoriaRepository categoriaRepository) {
		this.categoriaRepository = categoriaRepository;
	}

	@Override
	public List<Categoria> listar() {
		return categoriaRepository.findAll();
	}

	@Override
	public Categoria obtener(Long id) {
		return categoriaRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + id));
	}

	@Override
	public Categoria crear(Categoria categoria) {
		categoria.setId(null);
		return categoriaRepository.save(categoria);
	}

	@Override
	public Categoria actualizar(Long id, Categoria categoria) {
		Categoria existente = obtener(id);
		existente.setNombre(categoria.getNombre());
		existente.setDescripcion(categoria.getDescripcion());
		return categoriaRepository.save(existente);
	}

	@Override
	public void eliminar(Long id) {
		Categoria existente = obtener(id);
		categoriaRepository.delete(existente);
	}
}
