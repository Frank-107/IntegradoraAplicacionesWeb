package mx.edu.utez.proyecto1D.dto.profesor;

import java.util.List;

public record ResponseHojaCalificacionesDTO(ResponseMateriaDTO materia, List<ResponseFilaCalificacionesDTO> estudiantes) {
}