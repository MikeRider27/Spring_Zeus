package com.zeus.springboot.app.service.impl;

import com.zeus.springboot.app.dto.CompraRequest;
import com.zeus.springboot.app.dto.DetalleItemRequest;
import com.zeus.springboot.app.exception.OperacionInvalidaException;
import com.zeus.springboot.app.exception.RecursoNoEncontradoException;
import com.zeus.springboot.app.exception.StockInsuficienteException;
import com.zeus.springboot.app.model.*;
import com.zeus.springboot.app.repository.CompraRepository;
import com.zeus.springboot.app.repository.ProductoRepository;
import com.zeus.springboot.app.repository.ProveedorRepository;
import com.zeus.springboot.app.repository.UsuarioRepository;
import com.zeus.springboot.app.service.CompraService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CompraServiceImpl implements CompraService {

	private final CompraRepository compraRepository;
	private final ProductoRepository productoRepository;
	private final ProveedorRepository proveedorRepository;
	private final UsuarioRepository usuarioRepository;

	public CompraServiceImpl(CompraRepository compraRepository, ProductoRepository productoRepository,
			ProveedorRepository proveedorRepository, UsuarioRepository usuarioRepository) {
		this.compraRepository = compraRepository;
		this.productoRepository = productoRepository;
		this.proveedorRepository = proveedorRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public List<Compra> listar() {
		return compraRepository.findAllByOrderByFechaDesc();
	}

	@Override
	public Compra obtener(Long id) {
		return compraRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Compra no encontrada: " + id));
	}

	@Override
	@Transactional
	public Compra crear(CompraRequest request, String username) {
		Proveedor proveedor = proveedorRepository.findById(request.getProveedorId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Proveedor no encontrado: " + request.getProveedorId()));
		Usuario usuario = usuarioRepository.findByUsername(username)
				.orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + username));

		Compra compra = new Compra();
		compra.setProveedor(proveedor);
		compra.setUsuario(usuario);

		BigDecimal total = BigDecimal.ZERO;
		for (DetalleItemRequest item : request.getDetalles()) {
			Producto producto = productoRepository.findById(item.getProductoId())
					.orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + item.getProductoId()));

			BigDecimal precioUnitario = item.getPrecioUnitario() != null ? item.getPrecioUnitario() : producto.getPrecioCompra();
			BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(item.getCantidad()));

			DetalleCompra detalle = new DetalleCompra();
			detalle.setCompra(compra);
			detalle.setProducto(producto);
			detalle.setCantidad(item.getCantidad());
			detalle.setPrecioUnitario(precioUnitario);
			detalle.setSubtotal(subtotal);
			compra.getDetalles().add(detalle);

			producto.setStock(producto.getStock() + item.getCantidad());
			productoRepository.save(producto);

			total = total.add(subtotal);
		}

		compra.setTotal(total);
		return compraRepository.save(compra);
	}

	@Override
	@Transactional
	public Compra anular(Long id) {
		Compra compra = obtener(id);
		if ("ANULADA".equals(compra.getEstado())) {
			throw new OperacionInvalidaException("La compra ya se encuentra anulada");
		}
		for (DetalleCompra detalle : compra.getDetalles()) {
			Producto producto = detalle.getProducto();
			if (producto.getStock() < detalle.getCantidad()) {
				throw new StockInsuficienteException(
						"No se puede anular: el stock de '" + producto.getNombre() + "' ya fue consumido parcialmente");
			}
			producto.setStock(producto.getStock() - detalle.getCantidad());
			productoRepository.save(producto);
		}
		compra.setEstado("ANULADA");
		return compraRepository.save(compra);
	}
}
