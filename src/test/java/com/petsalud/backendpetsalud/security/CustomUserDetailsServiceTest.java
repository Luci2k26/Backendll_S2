package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.model.Rol;
import com.petsalud.backendpetsalud.model.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Autenticación: CustomUserDetailsService")
class CustomUserDetailsServiceTest {

	@Mock
	private UsuarioRepository usuarioRepository;
	@InjectMocks
	private CustomUserDetailsService service;

	@Test
	@DisplayName("Carga el usuario con su contraseña cifrada y su rol como ROLE_*")
	void cargaUsuarioConRol() {
		when(usuarioRepository.findByUsername("vet"))
				.thenReturn(Optional.of(new Usuario("vet", "$2a$hash", "Dra. Vet", Rol.VETERINARIO)));

		UserDetails details = service.loadUserByUsername("vet");

		assertEquals("vet", details.getUsername());
		assertEquals("$2a$hash", details.getPassword());
		assertTrue(details.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_VETERINARIO")));
	}

	@Test
	@DisplayName("Error: usuario inexistente lanza UsernameNotFoundException")
	void usuarioInexistente() {
		when(usuarioRepository.findByUsername("nadie")).thenReturn(Optional.empty());
		assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("nadie"));
	}
}
