package cl.barriodigital.catalog.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import cl.barriodigital.catalog.dto.FieldRequest;
import cl.barriodigital.catalog.dto.ProcedureRequest;
import cl.barriodigital.catalog.model.FieldType;
import cl.barriodigital.catalog.model.ProcedureIcons;

/** El catálogo inicial debe ser coherente: si no lo es, el arranque del servicio fallaría. */
class CatalogSeederTest {

    private static final Pattern KEY = Pattern.compile("^[a-z][a-zA-Z0-9]*$");

    @Test
    void losNombresDeTramiteNoSeRepiten() {
        Set<String> names = new HashSet<>();
        CatalogSeeder.seeds().forEach(s -> assertThat(names.add(s.name().toLowerCase())).as(s.name()).isTrue());
        assertThat(names).hasSizeBetween(10, 14);
    }

    @Test
    void cadaTramiteTieneSusPropiosCamposValidos() {
        for (ProcedureRequest seed : CatalogSeeder.seeds()) {
            assertThat(seed.fields()).as(seed.name()).isNotEmpty();
            Set<String> keys = new HashSet<>();
            for (FieldRequest f : seed.fields()) {
                assertThat(KEY.matcher(f.key()).matches()).as(seed.name() + "." + f.key()).isTrue();
                assertThat(keys.add(f.key())).as(seed.name() + " clave repetida " + f.key()).isTrue();
                if (f.type() == FieldType.SELECT) {
                    assertThat(f.options().split("\\|")).as(seed.name() + "." + f.key()).hasSizeGreaterThanOrEqualTo(2);
                }
            }
        }
    }

    @Test
    void lasVisitasEnTerrenoTienenCampoDireccion() {
        long conDireccion = CatalogSeeder.seeds().stream()
                .filter(s -> s.fields().stream().anyMatch(f -> "direccion".equals(f.key()))).count();
        assertThat(conDireccion).isGreaterThanOrEqualTo(8);
    }

    @Test
    void todosLosTramitesInicialesTienenUnIconoDeLaGaleria() {
        for (ProcedureRequest seed : CatalogSeeder.seeds()) {
            assertThat(CatalogSeeder.ICONS).as(seed.name()).containsKey(seed.name());
            assertThat(ProcedureIcons.ALLOWED).as(seed.name()).contains(CatalogSeeder.ICONS.get(seed.name()));
        }
    }
}
