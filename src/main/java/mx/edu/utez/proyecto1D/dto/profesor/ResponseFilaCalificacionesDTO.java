package mx.edu.utez.proyecto1D.dto.profesor;

import mx.edu.utez.proyecto1D.dto.estudiante.ResponseEstudianteDTO;

import java.util.Map;

// calificaciones: {unidad -> valor}. Si aun no hay calificacion el valor es null.
public record ResponseFilaCalificacionesDTO(ResponseEstudianteDTO estudiante, Map<Integer, Double> calificaciones) {
}