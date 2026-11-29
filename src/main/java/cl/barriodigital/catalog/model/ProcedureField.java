package cl.barriodigital.catalog.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Un campo del formulario de un trámite. La clave identifica la respuesta en la solicitud. */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "procedure_fields",
        uniqueConstraints = @UniqueConstraint(columnNames = { "procedure_id", "field_key" }))
public class ProcedureField {

    public static final int KEY_MAX = 40;
    public static final int LABEL_MAX = 120;
    public static final int HELP_MAX = 250;
    public static final int OPTIONS_MAX = 500;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "procedure_id", nullable = false)
    private ProcedureType procedure;

    @Column(name = "field_key", nullable = false, length = KEY_MAX)
    private String key;

    @Column(nullable = false, length = LABEL_MAX)
    private String label;

    @Enumerated(EnumType.STRING)
    @Column(name = "field_type", nullable = false, length = 20)
    private FieldType type;

    @Column(nullable = false)
    private boolean required;

    /** Texto de ayuda bajo el campo (opcional). */
    @Column(length = HELP_MAX)
    private String help;

    /** Opciones de una lista, separadas por «|». Solo aplica a SELECT. */
    @Column(length = OPTIONS_MAX)
    private String options;

    @Column(name = "position", nullable = false)
    private int position;
}
