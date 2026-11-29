package cl.barriodigital.catalog.dto;

import cl.barriodigital.catalog.model.FieldType;
import cl.barriodigital.catalog.model.ProcedureField;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Definición de un campo del formulario. El orden en la lista define el orden en pantalla. */
public record FieldRequest(
        @NotBlank(message = "Cada campo necesita una clave")
        @Pattern(regexp = "^[a-z][a-zA-Z0-9]*$",
                message = "La clave del campo debe empezar con minúscula y usar solo letras y números")
        @Size(max = ProcedureField.KEY_MAX, message = "La clave del campo admite hasta {max} caracteres")
        String key,

        @NotBlank(message = "Cada campo necesita un título")
        @Size(max = ProcedureField.LABEL_MAX, message = "El título del campo admite hasta {max} caracteres")
        String label,

        @NotNull(message = "Cada campo necesita un tipo")
        FieldType type,

        boolean required,

        @Size(max = ProcedureField.HELP_MAX, message = "La ayuda del campo admite hasta {max} caracteres")
        String help,

        @Size(max = ProcedureField.OPTIONS_MAX, message = "Las opciones admiten hasta {max} caracteres")
        String options) {
}
