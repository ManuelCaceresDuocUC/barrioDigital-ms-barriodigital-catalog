package cl.barriodigital.catalog.dto;

import java.util.Arrays;
import java.util.List;

import cl.barriodigital.catalog.model.FieldType;
import cl.barriodigital.catalog.model.ProcedureField;

public record FieldResponse(
        String key,
        String label,
        FieldType type,
        boolean required,
        String help,
        List<String> options) {

    public static FieldResponse from(ProcedureField field) {
        List<String> options = field.getOptions() == null || field.getOptions().isBlank()
                ? List.of()
                : Arrays.stream(field.getOptions().split("\\|")).map(String::trim).filter(o -> !o.isEmpty()).toList();
        return new FieldResponse(field.getKey(), field.getLabel(), field.getType(),
                field.isRequired(), field.getHelp(), options);
    }
}
