package com.petsalud.backendpetsalud.config;

import com.petsalud.backendpetsalud.model.CategoriaProducto;
import com.petsalud.backendpetsalud.model.Mascota;
import com.petsalud.backendpetsalud.model.Producto;
import com.petsalud.backendpetsalud.model.Propietario;
import com.petsalud.backendpetsalud.model.Rol;
import com.petsalud.backendpetsalud.model.Usuario;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.ProductoRepository;
import com.petsalud.backendpetsalud.repository.PropietarioRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Datos de demostración (solo si la BD está vacía). Cambiar las contraseñas en un entorno real. */
@Component
public class DataInitializer implements CommandLineRunner {

	private final UsuarioRepository usuarios;
	private final PropietarioRepository propietarios;
	private final MascotaRepository mascotas;
	private final ProductoRepository productos;
	private final PasswordEncoder encoder;

	public DataInitializer(UsuarioRepository usuarios, PropietarioRepository propietarios,
			MascotaRepository mascotas, ProductoRepository productos, PasswordEncoder encoder) {
		this.usuarios = usuarios;
		this.propietarios = propietarios;
		this.mascotas = mascotas;
		this.productos = productos;
		this.encoder = encoder;
	}

	@Override
	public void run(String... args) {
		if (usuarios.count() > 0) {
			return;
		}
		usuarios.save(new Usuario("admin", encoder.encode("admin123"), "Administrador", Rol.ADMINISTRADOR));
		usuarios.save(new Usuario("vet", encoder.encode("vet123"), "Dra. Veterinaria", Rol.VETERINARIO));
		usuarios.save(new Usuario("cliente", encoder.encode("cliente123"), "Cliente Demo", Rol.CLIENTE));

		Propietario dueno = propietarios.save(new Propietario("Cliente Demo", "cliente@petsalud.cl"));
		Mascota mascota = new Mascota("Firulais", "Perro", "Labrador", 4);
		dueno.agregarMascota(mascota);
		mascotas.save(mascota);

		productos.save(new Producto("Antiparasitario", CategoriaProducto.MEDICAMENTOS, 12000, 20, 5));
		productos.save(new Producto("Correa", CategoriaProducto.ACCESORIOS, 8000, 15, 3));
		productos.save(new Producto("Alimento Premium 10kg", CategoriaProducto.ALIMENTOS, 35000, 10, 2));
	}
}
