package com.zeus.springboot.app.repository;

import com.zeus.springboot.app.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
	Optional<Producto> findByCodigo(String codigo);
	boolean existsByCodigo(String codigo);

	@Query("SELECT p FROM Producto p WHERE p.stock <= p.stockMinimo AND p.activo = true")
	List<Producto> findConStockBajo();
}
