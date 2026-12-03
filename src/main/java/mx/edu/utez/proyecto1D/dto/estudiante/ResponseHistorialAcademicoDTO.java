package mx.edu.utez.proyecto1D.dto.estudiante;

import java.util.List;
import java.util.Map;

public record ResponseHistorialAcademicoDTO(
        ResponseEstudianteDTO estudiante,
        String carrera,
        String generacion,
        int cuatrimestreActual,
        Double promedioGeneral,
        List<CuatrimestreHistorial> cuatrimestres
) {
    public record CuatrimestreHistorial(
            int cuatrimestre,
            Double promedioCuatrimestre,
            List<MateriaHistorial> materias
    ) {
    }

    public record MateriaHistorial(
            Long idMateria,
            String nombreMateria,
            String profesor,
            int numUnidades,
            Map<Integer, Double> calificacionesPorUnidad,
            Double promedioFinal,
            String estatus
    ) {
    }
}