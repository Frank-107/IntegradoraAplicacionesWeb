package mx.edu.utez.proyecto1D.dto.carrera;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class AvanceGrupoDTO {
    private Long idGrupo;
    private String nombreGrupo;
    private String generacion;
    private Integer cuatrimestreActual;
    private Integer totalEstudiantes;
    private Integer calificacionesRegistradas;
    private Integer calificacionesEsperadas;
    private List<String> materiasCompletas;
    private List<String> materiasFaltantes;
}