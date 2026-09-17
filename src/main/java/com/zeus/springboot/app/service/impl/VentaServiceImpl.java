package com.zeus.springboot.app.service.impl;

import com.zeus.springboot.app.dto.DetalleItemRequest;
import com.zeus.springboot.app.dto.VentaRequest;
import com.zeus.springboot.app.exception.OperacionInvalidaException;
import com.zeus.springboot.app.exception.RecursoNoEncontradoException;
import com.zeus.springboot.app.exception.StockInsuficienteException;
import com.zeus.springboot.app.model.*;
import com.zeus.springboot.app.repository.ClienteRepository;
import com.zeus.springboot.app.repository.ProductoRepository;
import com.zeus.springboot.app.repository.UsuarioRepository;
import com.zeus.springboot.app.repository.VentaRepository;
import com.zeus.springboot.app.service.VentaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class VentaServiceImpl implements VentaService {

	private final VentaRepository ventaRepository;
	private final ProductoRepository productoRepository;
	private final ClienteRepository clienteRepository;
	private final UsuarioRepository usuarioRepository;

	public VentaServiceImpl(VentaRepository ventaRepository, ProductoRepository productoRepository,
			ClienteRepository clienteRepository, UsuarioRepository usuarioRepository) {
		this.ventaRepository = ventaRepository;
		this.productoRepository = productoRepository;
		this.clienteRepository = clienteRepository;
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	public List<Venta> listar() {
		return ventaRepository.findAllByOrderByFechaDesc();
	}

	@Override
	public Venta obtener(Long id) {
		return ventaRepository.findById(id)
				.orElseThrow(() -> new RecursoNoEncontradoException("Venta no encontrada: " + id));
	}

	@Override
	@Transactional
	public Venta crear(VentaRequest request, String username) {
		Cliente cliente = clienteRepository.findById(request.getClienteId())
				.orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado: " + request.getClienteId()));
		Usuario usuario = usuarioRepository.findByUsername(username)
				.orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado: " + username));

		Venta venta = new Venta();
		venta.setCliente(cliente);
		venta.setUsuario(usuario);

		BigDecimal total = BigDecimal.ZERO;
		for (DetalleItemRequest item : request.getDetalles()) {
			Producto producto = productoRepository.findById(item.getProductoId())
					.orElseThrow(() -> new RecursoNoEncontradoException("Producto no encontrado: " + item.getProductoId()));

			if (producto.getStock() < item.getCantidad()) {
				throw new StockInsuficienteException(
						"Stock insuficiente para el producto '" + producto.getNombre() + "' (disponible: " + producto.getStock() + ")");
			}

			BigDecimal precioUnitario = item.getPrecioUnitario() != null ? item.getPrecioUnitario() : producto.getPrecioVenta();
			BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(item.getCantidad()));

			DetalleVenta detalle = new DetalleVenta();
			detalle.setVenta(venta);
			detalle.setProducto(producto);
			detalle.setCantidad(item.getCantidad());
			detalle.setPrecioUnitario(precioUnitario);
			detalle.setSubtotal(subtotal);
			venta.getDetalles().add(detalle);

			producto.setStock(producto.getStock() - item.getCantidad());
			productoRepository.save(producto);

			total = total.add(subtotal);
		}

		venta.setTotal(total);
		return ventaRepository.save(venta);
	}

	@Override
	@Transactional
	public Venta anular(Long id) {
		Venta venta = obtener(id);
		if ("ANULADA".equals(venta.getEstado())) {
			throw new OperacionInvalidaException("La venta ya se encuentra anulada");
		}
		for (DetalleVenta detalle : venta.getDetalles()) {
			Producto producto = detalle.getProducto();
			producto.setStock(producto.getStock() + detalle.getCantidad());
			productoRepository.save(producto);
		}
		venta.setEstado("ANULADA");
		return ventaRepository.save(venta);
	}
}
