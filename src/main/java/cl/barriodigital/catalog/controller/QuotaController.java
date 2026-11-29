package cl.barriodigital.catalog.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.barriodigital.catalog.dto.ProcedureResponse;
import cl.barriodigital.catalog.dto.QuotaRequest;
import cl.barriodigital.catalog.dto.QuotaStatusResponse;
import cl.barriodigital.catalog.service.ProcedureService;
import cl.barriodigital.catalog.service.QuotaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/catalog/procedures/{id}/quota")
@PreAuthorize("hasAnyAuthority('Admin','Operador')")
public class QuotaController {

    private final QuotaService service;
    private final ProcedureService procedures;

    public QuotaController(QuotaService service, ProcedureService procedures) {
        this.service = service;
        this.procedures = procedures;
    }

    /** Ajusta el cupo diario del trámite (Admin y Operador). */
    @PutMapping
    public ProcedureResponse update(@PathVariable Long id, @Valid @RequestBody QuotaRequest request) {
        return procedures.updateQuota(id, request.dailyQuota());
    }

    /** Cupo configurado, usado y disponible hoy. */
    @GetMapping
    public QuotaStatusResponse status(@PathVariable Long id) {
        return service.status(id);
    }

    /** Descuenta un cupo: 200 si había, 409 si no quedaban. */
    @PostMapping("/consume")
    public QuotaStatusResponse consume(@PathVariable Long id) {
        return service.consume(id);
    }
}
