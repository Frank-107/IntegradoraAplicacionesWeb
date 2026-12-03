package mx.edu.utez.proyecto1D.dto.carrera; // Ajusta el paquete según tu proyecto

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.List;

@Data
@AllArgsConstructor
public class PlanEstudiosDTO {
    private Long idCarrera;
    private String nombreCarrera;
    private String clave;
    private Integer totalCuatrimestres;
    private List<CuatrimestrePlanDTO> cuatrimestres;

    @Data
    @AllArgsConstructor
    public static class CuatrimestrePlanDTO {
        private Integer cuatrimestre;
        private List<MateriaPlanDTO> materias;
    }

    @Data
    @AllArgsConstructor
    public static class MateriaPlanDTO {
        private Long idMateria;
        private String nombre;
        private Integer unidades;
        private String profesor;
    }
}