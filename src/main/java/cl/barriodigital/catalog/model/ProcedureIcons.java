package cl.barriodigital.catalog.model;

import java.util.Set;

/**
 * Galería de iconos que puede tener un trámite. El frontend dibuja cada clave; si se agrega una aquí,
 * hay que agregar su dibujo allá.
 */
public final class ProcedureIcons {

    public static final int MAX_LENGTH = 30;

    public static final Set<String> ALLOWED = Set.of(
            "crosswalk", "speed-bump", "road-sign", "bus-stop", "parking", "streetlight", "waste", "tree",
            "shop", "table", "plaza", "water", "home", "certificate", "document", "wrench");

    private ProcedureIcons() {
    }
}
