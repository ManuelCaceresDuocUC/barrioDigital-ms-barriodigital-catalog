package cl.barriodigital.catalog.service;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import cl.barriodigital.catalog.dto.FieldRequest;
import cl.barriodigital.catalog.dto.ProcedureRequest;
import cl.barriodigital.catalog.model.FieldType;
import cl.barriodigital.catalog.repository.ProcedureRepository;

/**
 * Carga los trámites municipales estándar (basados en los que ofrece la Municipalidad de Valparaíso)
 * que aún no existen. Se identifica por nombre, así que es seguro ejecutarlo en cada arranque y
 * no pisa lo que el administrador haya editado.
 *
 * Convención: el campo con clave {@code direccion} es la ubicación que usa el ticket de visita.
 */
@Component
public class CatalogSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogSeeder.class);

    /** Icono de cada trámite inicial (claves de {@code ProcedureIcons}). */
    static final Map<String, String> ICONS = Map.ofEntries(
            Map.entry("Demarcación de paso peatonal", "crosswalk"),
            Map.entry("Resalto reductor de velocidad", "speed-bump"),
            Map.entry("Señalización y demarcación vial", "road-sign"),
            Map.entry("Refugio peatonal", "bus-stop"),
            Map.entry("Estacionamiento reservado", "parking"),
            Map.entry("Reparación de luminaria pública", "streetlight"),
            Map.entry("Retiro de escombros o ramas", "waste"),
            Map.entry("Permiso de ocupación de bien nacional de uso público", "plaza"),
            Map.entry("Permiso de mesas y sillas en la vía pública", "table"),
            Map.entry("Subsidio al consumo de agua potable (SAP)", "water"),
            Map.entry("Exención de derechos de aseo domiciliario", "home"),
            Map.entry("Certificado de no deuda de aseo domiciliario", "certificate"));

    private final ProcedureRepository repository;
    private final ProcedureService service;

    public CatalogSeeder(ProcedureRepository repository, ProcedureService service) {
        this.repository = repository;
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        int created = 0;
        for (ProcedureRequest seed : seeds()) {
            String icon = ICONS.get(seed.name());
            if (!repository.existsByNameIgnoreCase(seed.name())) {
                service.create(new ProcedureRequest(seed.name(), seed.requirements(), seed.dailyQuota(),
                        seed.category(), seed.fields(), icon));
                created++;
            } else if (icon != null) {
                // Trámites cargados antes de que existieran los iconos.
                service.setIconIfMissing(seed.name(), icon);
            }
        }
        if (created > 0) {
            log.info("Catálogo inicial: se crearon {} trámites", created);
        }
    }

    static List<ProcedureRequest> seeds() {
        return List.of(
                // ---- Con visita en terreno ----
                new ProcedureRequest("Demarcación de paso peatonal",
                        "Indica la dirección exacta y el motivo. Una cuadrilla de Tránsito visitará el lugar.",
                        15, "Tránsito", List.of(
                                text("direccion", "Dirección del cruce", true, "Calle y número, o esquina más cercana"),
                                text("entreCalles", "Entre qué calles", false, null),
                                select("motivo", "Motivo", true, "Cercanía a colegio|Alto flujo peatonal|Adultos mayores|Otro"),
                                area("observaciones", "Observaciones", false))),
                new ProcedureRequest("Resalto reductor de velocidad",
                        "Indica la dirección y por qué se necesita. Tránsito evaluará el lugar en terreno.",
                        10, "Tránsito", List.of(
                                text("direccion", "Dirección", true, "Calle y número, o esquina más cercana"),
                                number("velocidadObservada", "Velocidad típica de los autos (km/h)", false),
                                number("vecinosRespaldan", "Vecinos que respaldan la solicitud", false),
                                area("motivo", "Motivo de la solicitud", true))),
                new ProcedureRequest("Señalización y demarcación vial",
                        "Indica la dirección y qué señal falta o está dañada.",
                        15, "Tránsito", List.of(
                                text("direccion", "Dirección", true, "Calle y número, o esquina más cercana"),
                                select("tipoSenal", "Tipo de señal", true,
                                        "Pare|Ceda el paso|Límite de velocidad|Demarcación de calzada|Otra"),
                                area("descripcion", "Descripción", true))),
                new ProcedureRequest("Refugio peatonal",
                        "Indica el paradero y las líneas de locomoción colectiva que lo usan.",
                        5, "Tránsito", List.of(
                                text("direccion", "Dirección del paradero", true, null),
                                text("lineas", "Líneas de locomoción", false, "Ejemplo: 612, 801"),
                                area("motivo", "Motivo de la solicitud", true))),
                new ProcedureRequest("Estacionamiento reservado",
                        "Indica el motivo y la patente del vehículo. Tránsito revisará el lugar antes de autorizarlo.",
                        10, "Tránsito", List.of(
                                text("direccion", "Dirección", true, null),
                                select("motivo", "Motivo", true, "Discapacidad|Carga y descarga|Institución|Otro"),
                                text("patente", "Patente del vehículo", false, null),
                                area("justificacion", "Justificación", true))),
                new ProcedureRequest("Reparación de luminaria pública",
                        "Indica la dirección y el número del poste si lo ves (suele estar en una placa).",
                        20, "Alumbrado público", List.of(
                                text("direccion", "Dirección", true, "Calle y número, o esquina más cercana"),
                                text("numeroPoste", "Número del poste", false, null),
                                select("problema", "Problema", true, "No enciende|Intermitente|Poste dañado|Otro"),
                                number("diasSinLuz", "Días sin luz", false))),
                new ProcedureRequest("Retiro de escombros o ramas",
                        "Indica qué hay que retirar y cómo llega un camión al lugar.",
                        20, "Aseo y ornato", List.of(
                                text("direccion", "Dirección", true, null),
                                select("tipoResiduo", "Tipo de residuo", true,
                                        "Escombros|Ramas y poda|Voluminosos|Otro"),
                                select("volumen", "Volumen aproximado", true, "Menos de 1 m³|De 1 a 3 m³|Más de 3 m³"),
                                check("accesoCamion", "Un camión puede llegar hasta el lugar"))),
                new ProcedureRequest("Permiso de ocupación de bien nacional de uso público",
                        "Para usar un espacio público (plaza, vereda, calzada) por un tiempo determinado.",
                        10, "Comercio y permisos", List.of(
                                text("rutSolicitante", "RUT del solicitante", true, "Con guion y dígito verificador"),
                                text("direccion", "Dirección del espacio a ocupar", true, null),
                                date("fechaInicio", "Fecha de inicio", true),
                                date("fechaTermino", "Fecha de término", true),
                                number("superficie", "Superficie (m²)", false),
                                area("proposito", "Para qué se usará", true))),
                new ProcedureRequest("Permiso de mesas y sillas en la vía pública",
                        "Para locales que quieren instalar mesas y sillas en la vereda.",
                        10, "Comercio y permisos", List.of(
                                text("nombreLocal", "Nombre del local", true, null),
                                text("direccion", "Dirección del local", true, null),
                                number("cantidadMesas", "Cantidad de mesas", true),
                                text("horario", "Horario de uso", false, "Ejemplo: 12:00 a 22:00"))),
                // ---- Sin visita (administrativos) ----
                new ProcedureRequest("Subsidio al consumo de agua potable (SAP)",
                        "Debes pertenecer al Registro Social de Hogares y tener cuenta al día con la empresa sanitaria.",
                        100, "Social", List.of(
                                text("rutJefeHogar", "RUT del jefe o jefa de hogar", true, "Con guion y dígito verificador"),
                                number("personasHogar", "Personas en el hogar", true),
                                text("numeroCliente", "Número de cliente de la empresa sanitaria", true, null),
                                select("tramoRsh", "Tramo del Registro Social de Hogares", true,
                                        "Hasta 40%|41% a 50%|51% a 60%|61% a 70%|Más de 70%"))),
                new ProcedureRequest("Exención de derechos de aseo domiciliario",
                        "Para propietarios que cumplen los requisitos de la ordenanza de aseo.",
                        100, "Social", List.of(
                                text("rolPropiedad", "Rol de la propiedad", true, "Está en tu boleta de contribuciones"),
                                text("direccion", "Dirección de la propiedad", true, null),
                                select("tramoRsh", "Tramo del Registro Social de Hogares", true,
                                        "Hasta 40%|41% a 60%|Más de 60%"),
                                area("antecedentes", "Antecedentes adicionales", false))),
                new ProcedureRequest("Certificado de no deuda de aseo domiciliario",
                        "Se emite si la propiedad no tiene deuda de aseo.",
                        200, "Certificados", List.of(
                                text("rolPropiedad", "Rol de la propiedad", true, "Está en tu boleta de contribuciones"),
                                text("direccion", "Dirección de la propiedad", true, null),
                                select("finalidad", "Para qué lo necesitas", true,
                                        "Compraventa|Trámite bancario|Otro trámite municipal|Otro"))));
    }

    private static FieldRequest text(String key, String label, boolean required, String help) {
        return new FieldRequest(key, label, FieldType.TEXT, required, help, null);
    }

    private static FieldRequest area(String key, String label, boolean required) {
        return new FieldRequest(key, label, FieldType.TEXTAREA, required, null, null);
    }

    private static FieldRequest number(String key, String label, boolean required) {
        return new FieldRequest(key, label, FieldType.NUMBER, required, null, null);
    }

    private static FieldRequest date(String key, String label, boolean required) {
        return new FieldRequest(key, label, FieldType.DATE, required, null, null);
    }

    private static FieldRequest select(String key, String label, boolean required, String options) {
        return new FieldRequest(key, label, FieldType.SELECT, required, null, options);
    }

    private static FieldRequest check(String key, String label) {
        return new FieldRequest(key, label, FieldType.CHECKBOX, false, null, null);
    }
}
