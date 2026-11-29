package cl.barriodigital.catalog.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import cl.barriodigital.catalog.dto.FieldRequest;
import cl.barriodigital.catalog.dto.ProcedureRequest;
import cl.barriodigital.catalog.exception.InvalidProcedureException;
import cl.barriodigital.catalog.exception.ProcedureNotFoundException;
import cl.barriodigital.catalog.model.FieldType;
import cl.barriodigital.catalog.model.ProcedureType;
import cl.barriodigital.catalog.repository.ProcedureRepository;

/** Baja y alta lógica de los tipos de trámite. */
class ProcedureServiceTest {

    private final ProcedureRepository repository = mock(ProcedureRepository.class);
    private final ProcedureService service = new ProcedureService(repository);

    private static ProcedureType procedure(boolean active) {
        ProcedureType p = new ProcedureType();
        p.setName("Poda de árbol");
        p.setRequirements("Dirección exacta");
        p.setDailyQuota(5);
        p.setActive(active);
        return p;
    }

    @Test
    void activarReactivaUnTipoDesactivado() {
        ProcedureType inactivo = procedure(false);
        when(repository.findById(3L)).thenReturn(Optional.of(inactivo));

        service.activate(3L);

        assertThat(inactivo.isActive()).isTrue();
    }

    @Test
    void activarUnTipoYaActivoEsIdempotente() {
        ProcedureType activo = procedure(true);
        when(repository.findById(3L)).thenReturn(Optional.of(activo));

        service.activate(3L);

        assertThat(activo.isActive()).isTrue();
    }

    @Test
    void activarUnTipoInexistenteLanzaNoEncontrado() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.activate(99L)).isInstanceOf(ProcedureNotFoundException.class);
    }

    @Test
    void desactivarYVolverAActivarDejaElTipoComoAntes() {
        ProcedureType tipo = procedure(true);
        when(repository.findById(3L)).thenReturn(Optional.of(tipo));

        service.deactivate(3L);
        assertThat(tipo.isActive()).isFalse();

        service.activate(3L);
        assertThat(tipo.isActive()).isTrue();
        assertThat(tipo.getName()).isEqualTo("Poda de árbol");
        assertThat(tipo.getDailyQuota()).isEqualTo(5);
    }

    private static ProcedureRequest request(List<FieldRequest> fields) {
        return new ProcedureRequest("Poda de árbol", "Dirección exacta", 5, "Aseo", fields);
    }

    @Test
    void editarSincronizaCamposPorClaveSinDuplicarlos() {
        ProcedureType tipo = procedure(true);
        when(repository.findById(3L)).thenReturn(Optional.of(tipo));
        when(repository.saveAndFlush(org.mockito.ArgumentMatchers.any(ProcedureType.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        service.update(3L, request(List.of(
                new FieldRequest("direccion", "Dirección", FieldType.TEXT, true, null, null),
                new FieldRequest("especie", "Especie", FieldType.TEXT, false, null, null))));
        var direccion = tipo.getFields().get(0);

        service.update(3L, request(List.of(
                new FieldRequest("direccion", "Dirección exacta", FieldType.TEXT, true, null, null))));

        assertThat(tipo.getFields()).hasSize(1);
        assertThat(tipo.getFields().get(0)).isSameAs(direccion);
        assertThat(tipo.getFields().get(0).getLabel()).isEqualTo("Dirección exacta");
    }

    @Test
    void clavesDeCampoRepetidasSeRechazan() {
        ProcedureType tipo = procedure(true);
        when(repository.findById(3L)).thenReturn(Optional.of(tipo));

        assertThatThrownBy(() -> service.update(3L, request(List.of(
                new FieldRequest("direccion", "Dirección", FieldType.TEXT, true, null, null),
                new FieldRequest("direccion", "Otra", FieldType.TEXT, false, null, null)))))
                .isInstanceOf(InvalidProcedureException.class);
    }

    @Test
    void unaListaNecesitaAlMenosDosOpciones() {
        ProcedureType tipo = procedure(true);
        when(repository.findById(3L)).thenReturn(Optional.of(tipo));

        assertThatThrownBy(() -> service.update(3L, request(List.of(
                new FieldRequest("motivo", "Motivo", FieldType.SELECT, true, null, "Solo una")))))
                .isInstanceOf(InvalidProcedureException.class);
    }

    @Test
    void cambiarElCupoNoTocaLosCampos() {
        ProcedureType tipo = procedure(true);
        when(repository.findById(3L)).thenReturn(Optional.of(tipo));

        service.updateQuota(3L, 40);

        assertThat(tipo.getDailyQuota()).isEqualTo(40);
        assertThat(tipo.getRequirements()).isEqualTo("Dirección exacta");
    }

    @Test
    void unIconoFueraDeLaGaleriaSeRechaza() {
        ProcedureType tipo = procedure(true);
        when(repository.findById(3L)).thenReturn(Optional.of(tipo));

        assertThatThrownBy(() -> service.update(3L, new ProcedureRequest("Poda de árbol", "Dirección exacta", 5,
                "Aseo", List.of(), "no-existe"))).isInstanceOf(InvalidProcedureException.class);
    }

    @Test
    void elIconoInicialNoPisaUnoYaElegido() {
        ProcedureType conIcono = procedure(true);
        conIcono.setIcon("tree");
        ProcedureType sinIcono = procedure(true);
        when(repository.findByNameIgnoreCase("Poda de árbol")).thenReturn(Optional.of(conIcono), Optional.of(sinIcono));

        service.setIconIfMissing("Poda de árbol", "waste");
        service.setIconIfMissing("Poda de árbol", "waste");

        assertThat(conIcono.getIcon()).isEqualTo("tree");
        assertThat(sinIcono.getIcon()).isEqualTo("waste");
    }
}
