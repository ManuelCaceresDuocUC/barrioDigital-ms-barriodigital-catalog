package cl.barriodigital.catalog.model;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.ColumnDefault;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "procedure_types")
public class ProcedureType {

    public static final int NAME_MAX = 100;
    public static final int REQUIREMENTS_MAX = 1000;
    public static final int CATEGORY_MAX = 60;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = NAME_MAX)
    private String name;

    @Column(nullable = false, length = REQUIREMENTS_MAX)
    private String requirements;

    @Column(name = "daily_quota", nullable = false)
    private Integer dailyQuota;

    @Column(nullable = false)
    private boolean active = true;

    /** Agrupa los trámites en pantalla (Tránsito, Comercial, Social…). */
    @ColumnDefault("'General'")
    @Column(nullable = false, length = CATEGORY_MAX)
    private String category = "General";

    /** Clave del icono (ver {@link ProcedureIcons}); nulo si no se eligió uno. */
    @Column(length = ProcedureIcons.MAX_LENGTH)
    private String icon;

    @OneToMany(mappedBy = "procedure", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<ProcedureField> fields = new ArrayList<>();
}
