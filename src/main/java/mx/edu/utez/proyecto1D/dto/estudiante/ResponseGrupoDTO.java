package mx.edu.utez.proyecto1D.dto.estudiante;

import mx.edu.utez.proyecto1D.model.estudiante.Grupo;

public record ResponseGrupoDTO(Long id, Long idGeneracion, char letra, int cuatrimestreActual, char estado) {

    public static ResponseGrupoDTO from(Grupo g) {
        if (g == null) return null;
        return new ResponseGrupoDTO(g.getId(), g.getId_generacion(), g.getLetra(),
                g.getCuatrimestre_actual(), g.getEstado());
    }
}