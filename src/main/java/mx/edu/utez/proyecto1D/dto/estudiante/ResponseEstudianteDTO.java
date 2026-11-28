package mx.edu.utez.proyecto1D.dto.estudiante;

import mx.edu.utez.proyecto1D.model.estudiante.EstadoEstudiante;
import mx.edu.utez.proyecto1D.model.estudiante.Estudiante;

public record ResponseEstudianteDTO(
        Long id,
        String matricula,
        String nombre,
        String apellidoPaterno,
        String apellidoMaterno,
        String contacto,
        EstadoEstudiante estado,
        ResponseGrupoDTO grupo) {

    public static ResponseEstudianteDTO from(Estudiante e) {
        return new ResponseEstudianteDTO(e.getId(), e.getMatricula(), e.getNombre(),
                e.getApellidoPaterno(), e.getApellidoMaterno(), e.getContacto(),
                e.getEstado(), ResponseGrupoDTO.from(e.getGrupo()));
    }
}