package com.zeus.springboot.app.service.impl;

import com.zeus.springboot.app.exception.RecursoNoEncontradoException;
import com.zeus.springboot.app.model.Categoria;
import com.zeus.springboot.app.model.Producto;
import com.zeus.springboot.app.repository.CategoriaRepository;
import com.zeus.springboot.app.repository.ProductoRepository;
import com.zeus.springboot.app.service.ProductoService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductoServiceImpl implements ProductoService {

	private final ProductoRepository productoRepository;
	private final CategoriaRepository categoriaRepository;

	public ProductoServiceImpl(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
		this.productoRepository = productoRepository;
		this.categoriaRepository = categoriaRepository;
	}

	@Override
	public List<Producto> listar() {
		return productoRepository.findAll();
	}

	@Override
	public List<Producto> listarStockBajo() {
		return productoRepository.findConStockBajo();
	}

	@Override
	public Producto obtener(Long id) {
		return productoRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + id));
	}

	private Categoria resolverCategoria(Producto producto) {
		if (producto.getCategoria() == null || producto.getCategoria().getId() == null) {
			return null;
		}
		return categoriaRepository.findById(producto.getCategoria().getId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Categoría no encontrada: " + producto.getCategoria().getId()));
	}

	@Override
	public Producto crear(Producto producto) {
		producto.setId(null);
		producto.setCategoria(resolverCategoria(producto));
		return productoRepository.save(producto);
	}

	@Override
	public Producto actualizar(Long id, Producto producto) {
		Producto existente = obtener(id);
		existente.setCodigo(producto.getCodigo());
		existente.setNombre(producto.getNombre());
		existente.setDescripcion(producto.getDescripcion());
		existente.setCategoria(resolverCategoria(producto));
		existente.setPrecioCompra(producto.getPrecioCompra());
		existente.setPrecioVenta(producto.getPrecioVenta());
		existente.setStock(producto.getStock());
		existente.setStockMinimo(producto.getStockMinimo());
		existente.setActivo(producto.isActivo());
		return productoRepository.save(existente);
	}

	@Override
	public void eliminar(Long id) {
		Producto existente = obtener(id);
		productoRepository.delete(existente);
	}
}
