package mx.edu.utez.proyecto1D.dto.profesor;

import mx.edu.utez.proyecto1D.dto.estudiante.ResponseGrupoDTO;

import java.util.List;

public record ResponseGrupoMateriasDTO(ResponseGrupoDTO grupo, List<ResponseMateriaDTO> materias) {
}