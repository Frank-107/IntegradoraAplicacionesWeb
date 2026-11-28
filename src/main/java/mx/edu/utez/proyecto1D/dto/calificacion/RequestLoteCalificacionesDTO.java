package mx.edu.utez.proyecto1D.dto.calificacion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RequestLoteCalificacionesDTO {

    @NotNull(message = "el id del profesor es requerido")
    private Long idProfesor;

    @NotNull(message = "el id de la materia es requerido")
    private Long idMateria;

    @NotNull(message = "el id del grupo es requerido")
    private Long idGrupo;

    @NotEmpty(message = "la lista de calificaciones no puede estar vacia")
    @Valid
    private List<Item> items;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Item {
        @NotNull(message = "el id del estudiante es requerido")
        private Long idEstudiante;

        @NotNull(message = "la unidad es requerida")
        private Integer unidad;

        @NotNull(message = "el valor es requerido")
        private Double valor;
    }
}