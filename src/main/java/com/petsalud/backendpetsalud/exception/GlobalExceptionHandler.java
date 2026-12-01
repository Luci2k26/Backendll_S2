package com.petsalud.backendpetsalud.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

/** Traduce las excepciones de dominio a códigos HTTP coherentes. */
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(RecursoNoEncontradoException.class)
	public ResponseEntity<Map<String, String>> noEncontrado(RecursoNoEncontradoException ex) {
		return respuesta(HttpStatus.NOT_FOUND, ex);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, String>> solicitudInvalida(IllegalArgumentException ex) {
		return respuesta(HttpStatus.BAD_REQUEST, ex);
	}

	@ExceptionHandler({ IllegalStateException.class, StockInsuficienteException.class })
	public ResponseEntity<Map<String, String>> conflicto(RuntimeException ex) {
		return respuesta(HttpStatus.CONFLICT, ex);
	}

	@ExceptionHandler(SecurityException.class)
	public ResponseEntity<Map<String, String>> prohibido(SecurityException ex) {
		return respuesta(HttpStatus.FORBIDDEN, ex);
	}

	private ResponseEntity<Map<String, String>> respuesta(HttpStatus estado, RuntimeException ex) {
		return ResponseEntity.status(estado).body(Map.of("error", ex.getMessage()));
	}
}
