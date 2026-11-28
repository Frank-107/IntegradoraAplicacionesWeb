package mx.edu.utez.proyecto1D.dto.grupo;

import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Grupo;

import java.util.List;

public record ResponseGrupoDetalleDTO(
        Long id,
        Long idGeneracion,
        char letra,
        int cuatrimestreActual,
        char estado,
        List<EstudianteResumen> estudiantes) {

    public record EstudianteResumen(Long id, String matricula, String nombre,
                                    String apellidoPaterno, String apellidoMaterno,
                                    EstadoEstudiante estado) {
        public static EstudianteResumen from(Estudiante e) {
            return new EstudianteResumen(e.getId(), e.getMatricula(), e.getNombre(),
                    e.getApellidoPaterno(), e.getApellidoMaterno(), e.getEstado());
        }
    }

    public static ResponseGrupoDetalleDTO from(Grupo g, List<Estudiante> estudiantes) {
        return new ResponseGrupoDetalleDTO(g.getId(), g.getId_generacion(), g.getLetra(),
                g.getCuatrimestre_actual(), g.getEstado(),
                estudiantes.stream().map(EstudianteResumen::from).toList());
    }
}