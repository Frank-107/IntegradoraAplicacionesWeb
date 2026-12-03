package mx.edu.utez.proyecto1D.model.usuario;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_Usuario")
    private Long idUsuario;

    @Column(name = "Correo", length = 100, nullable = false, unique = true)
    private String correo;

    @JsonIgnore
    @Column(name = "Contrasena", length = 100, nullable = false)
    private String contrasena;

    @Enumerated(EnumType.STRING)
    @Column(name = "Rol", length = 20, nullable = false)
    private RolUsuario rol;

    @Enumerated(EnumType.STRING)
    @Column(name = "Estado", length = 10, nullable = false)
    private EstadoUsuario estado = EstadoUsuario.ACTIVO;
}
