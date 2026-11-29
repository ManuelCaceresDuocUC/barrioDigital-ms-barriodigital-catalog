package cl.barriodigital.catalog.service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.barriodigital.catalog.dto.FieldRequest;
import cl.barriodigital.catalog.dto.ProcedureRequest;
import cl.barriodigital.catalog.dto.ProcedureResponse;
import cl.barriodigital.catalog.exception.DuplicateProcedureException;
import cl.barriodigital.catalog.exception.InvalidProcedureException;
import cl.barriodigital.catalog.exception.ProcedureNotFoundException;
import cl.barriodigital.catalog.model.FieldType;
import cl.barriodigital.catalog.model.ProcedureField;
import cl.barriodigital.catalog.model.ProcedureIcons;
import cl.barriodigital.catalog.model.ProcedureType;
import cl.barriodigital.catalog.repository.ProcedureRepository;

@Service
public class ProcedureService {

    private final ProcedureRepository repository;

    public ProcedureService(ProcedureRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProcedureResponse> list(boolean includeInactive) {
        List<ProcedureType> procedures = includeInactive
                ? repository.findAllByOrderByNameAsc()
                : repository.findByActiveTrueOrderByNameAsc();
        return procedures.stream().map(ProcedureResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProcedureResponse get(Long id, boolean includeInactive) {
        return ProcedureResponse.from(find(id, includeInactive));
    }

    @Transactional
    public ProcedureResponse create(ProcedureRequest request) {
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCase(name)) {
            throw new DuplicateProcedureException(name);
        }
        ProcedureType entity = new ProcedureType();
        apply(entity, request, name);
        return save(entity, name);
    }

    @Transactional
    public ProcedureResponse update(Long id, ProcedureRequest request) {
        ProcedureType entity = find(id, true);
        String name = request.name().trim();
        if (repository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateProcedureException(name);
        }
        apply(entity, request, name);
        return save(entity, name);
    }

    /** Baja lógica: el tipo deja de ofrecerse pero se conserva para las solicitudes existentes. */
    @Transactional
    public void deactivate(Long id) {
        find(id, true).setActive(false);
    }

    /** Reactiva un tipo dado de baja. Es idempotente: si ya estaba activo no cambia nada. */
    @Transactional
    public void activate(Long id) {
        find(id, true).setActive(true);
    }

    /** Cambia solo el cupo diario: es lo que puede ajustar el Operador. */
    @Transactional
    public ProcedureResponse updateQuota(Long id, int dailyQuota) {
        ProcedureType entity = find(id, true);
        entity.setDailyQuota(dailyQuota);
        return ProcedureResponse.from(entity);
    }

    private ProcedureType find(Long id, boolean includeInactive) {
        return (includeInactive
                ? repository.findById(id)
                : repository.findByIdAndActiveTrue(id))
                .orElseThrow(() -> new ProcedureNotFoundException(id));
    }

    private void apply(ProcedureType entity, ProcedureRequest request, String name) {
        entity.setName(name);
        entity.setRequirements(request.requirements().trim());
        entity.setDailyQuota(request.dailyQuota());
        entity.setCategory(request.category() == null || request.category().isBlank()
                ? "General" : request.category().trim());
        applyFields(entity, request.fields() == null ? List.of() : request.fields());
        entity.setIcon(validIcon(request.icon()));
    }

    private static String validIcon(String icon) {
        if (icon == null || icon.isBlank()) {
            return null;
        }
        String clean = icon.trim();
        if (!ProcedureIcons.ALLOWED.contains(clean)) {
            throw new InvalidProcedureException("El icono '" + clean + "' no existe en la galería");
        }
        return clean;
    }

    /** Asigna el icono a un trámite que aún no tiene uno (no pisa la elección del administrador). */
    @Transactional
    public void setIconIfMissing(String name, String icon) {
        repository.findByNameIgnoreCase(name)
                .filter(p -> p.getIcon() == null)
                .ifPresent(p -> p.setIcon(validIcon(icon)));
    }

    /**
     * Sincroniza los campos por clave (actualiza los que siguen, agrega los nuevos, quita los que faltan).
     * No se borra y se vuelve a insertar: Hibernate ejecuta los INSERT antes que los DELETE y chocaría
     * con la restricción UNIQUE (trámite, clave).
     */
    private void applyFields(ProcedureType entity, List<FieldRequest> requested) {
        Set<String> keys = new HashSet<>();
        for (FieldRequest f : requested) {
            if (!keys.add(f.key())) {
                throw new InvalidProcedureException("La clave de campo '" + f.key() + "' está repetida");
            }
            if (f.type() == FieldType.SELECT && parseOptions(f.options()).size() < 2) {
                throw new InvalidProcedureException(
                        "El campo '" + f.label() + "' es una lista y necesita al menos dos opciones");
            }
        }

        Map<String, ProcedureField> current = new LinkedHashMap<>();
        entity.getFields().forEach(f -> current.put(f.getKey(), f));
        entity.getFields().removeIf(f -> !keys.contains(f.getKey()));

        int position = 0;
        for (FieldRequest f : requested) {
            ProcedureField field = current.get(f.key());
            if (field == null) {
                field = new ProcedureField();
                field.setProcedure(entity);
                field.setKey(f.key());
                entity.getFields().add(field);
            }
            field.setLabel(f.label().trim());
            field.setType(f.type());
            field.setRequired(f.required());
            field.setHelp(f.help() == null || f.help().isBlank() ? null : f.help().trim());
            field.setOptions(f.type() == FieldType.SELECT ? String.join("|", parseOptions(f.options())) : null);
            field.setPosition(position++);
        }
    }

    private static List<String> parseOptions(String raw) {
        if (raw == null) {
            return List.of();
        }
        return Arrays.stream(raw.split("\\|")).map(String::trim).filter(o -> !o.isEmpty()).distinct().toList();
    }

    private ProcedureResponse save(ProcedureType entity, String name) {
        try {
            return ProcedureResponse.from(repository.saveAndFlush(entity));
        } catch (DataIntegrityViolationException ex) {
            // Carrera entre dos altas con el mismo nombre: la restricción UNIQUE de la BD es la última defensa.
            throw new DuplicateProcedureException(name);
        }
    }
}
