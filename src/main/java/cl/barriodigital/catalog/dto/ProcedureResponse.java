package cl.barriodigital.catalog.dto;

import java.util.List;

import cl.barriodigital.catalog.model.ProcedureType;

public record ProcedureResponse(
        Long id,
        String name,
        String requirements,
        Integer dailyQuota,
        boolean active,
        String category,
        List<FieldResponse> fields,
        String icon) {

    public static ProcedureResponse from(ProcedureType entity) {
        return new ProcedureResponse(
                entity.getId(),
                entity.getName(),
                entity.getRequirements(),
                entity.getDailyQuota(),
                entity.isActive(),
                entity.getCategory(),
                entity.getFields().stream().map(FieldResponse::from).toList(),
                entity.getIcon());
    }
}
