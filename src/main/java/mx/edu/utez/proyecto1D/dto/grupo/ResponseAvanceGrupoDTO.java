package mx.edu.utez.proyecto1D.dto.grupo;

import java.util.List;

public record ResponseAvanceGrupoDTO(
        Long idGrupo,
        char letra,
        int cuatrimestreActual,
        Integer totalCuatrimestres,
        char estado,
        Long idGeneracion,
        String nombreGeneracion,
        Long idCarrera,
        String nombreCarrera,
        int totalEstudiantesActivos,
        long calificacionesRegistradas,
        long calificacionesEsperadas,
        double porcentajeAvanceCuatrimestre,
        List<AvanceMateria> materias
) {
    public record AvanceMateria(
            Long idMateria,
            String nombreMateria,
            String nombreProfesor,
            int numUnidades,
            long calificacionesRegistradas,
            long calificacionesEsperadas,
            double porcentajeAvance
    ) {
    }
}