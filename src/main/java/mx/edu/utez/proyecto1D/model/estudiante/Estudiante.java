package mx.edu.utez.proyecto1D.model.estudiante;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import mx.edu.utez.proyecto1D.model.usuario.Usuario;

@Table(name = "estudiante")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Estudiante {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false, length = 10)
    private String matricula;

    @Column(nullable = false, length = 50)
    private String apellidoPaterno;

    @Column(length = 50)
    private String apellidoMaterno;

    @Column(length = 100)
    private String contacto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoEstudiante estado = EstadoEstudiante.ACTIVO;
    @ManyToOne
    @JoinColumn(name = "id_grupo")
    private Grupo grupo;

    @OneToOne
    @JoinColumn(name = "id_usuario", unique = true)
    private Usuario usuario;

}

