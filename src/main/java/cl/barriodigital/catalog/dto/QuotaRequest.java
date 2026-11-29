package cl.barriodigital.catalog.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** Nuevo cupo diario de un trámite. */
public record QuotaRequest(
        @NotNull(message = "El cupo diario es obligatorio")
        @Min(value = 0, message = "El cupo diario no puede ser negativo")
        Integer dailyQuota) {
}
