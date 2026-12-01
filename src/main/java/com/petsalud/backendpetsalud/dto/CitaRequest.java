package com.petsalud.backendpetsalud.dto;

import java.time.LocalDateTime;

public record CitaRequest(Long mascotaId, Long veterinarioId, LocalDateTime fechaHora) {
}
