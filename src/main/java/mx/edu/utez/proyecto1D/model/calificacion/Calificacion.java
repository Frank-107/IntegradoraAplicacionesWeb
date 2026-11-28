package mx.edu.utez.proyecto1D.model.calificacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.model.materia.Materia;

import java.math.BigDecimal;

@Table(name = "calificacion", uniqueConstraints = @UniqueConstraint(columnNames = {"id_estudiante", "id_materia", "unidad"}))
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_estudiante", nullable = false)
    private Estudiante estudiante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_materia", nullable = false)
    private Materia materia;

    @Column(nullable = false)
    private Short unidad;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal valor;
}
