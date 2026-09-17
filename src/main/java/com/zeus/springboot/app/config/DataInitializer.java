package com.zeus.springboot.app.config;

import com.zeus.springboot.app.model.Categoria;
import com.zeus.springboot.app.model.Usuario;
import com.zeus.springboot.app.repository.CategoriaRepository;
import com.zeus.springboot.app.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

	private final UsuarioRepository usuarioRepository;
	private final CategoriaRepository categoriaRepository;
	private final PasswordEncoder passwordEncoder;

	public DataInitializer(UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository,
			PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.categoriaRepository = categoriaRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public void run(String... args) {
		if (usuarioRepository.count() == 0) {
			Usuario admin = new Usuario();
			admin.setUsername("admin");
			admin.setPassword(passwordEncoder.encode("admin123"));
			admin.setNombreCompleto("Administrador");
			admin.setRol("ADMIN");
			admin.setActivo(true);
			usuarioRepository.save(admin);
		}

		if (categoriaRepository.count() == 0) {
			Categoria general = new Categoria();
			general.setNombre("General");
			general.setDescripcion("Categoría por defecto");
			categoriaRepository.save(general);
		}
	}
}
