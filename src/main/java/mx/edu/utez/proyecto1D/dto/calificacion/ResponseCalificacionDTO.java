package mx.edu.utez.proyecto1D.dto.calificacion;

import mx.edu.utez.proyecto1D.model.calificacion.Calificacion;

public record ResponseCalificacionDTO(Long id, Long idEstudiante, Long idMateria, Integer unidad, Double valor) {

    public static ResponseCalificacionDTO from(Calificacion c) {
        return new ResponseCalificacionDTO(c.getId(), c.getEstudiante().getId(),
                c.getMateria().getIdMateria(), c.getUnidad(), c.getValor());
    }
}