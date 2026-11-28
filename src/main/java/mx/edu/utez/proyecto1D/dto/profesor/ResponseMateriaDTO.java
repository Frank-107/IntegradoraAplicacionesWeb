package mx.edu.utez.proyecto1D.dto.profesor;

import mx.edu.utez.proyecto1D.model.materia.Materia;

public record ResponseMateriaDTO(Long idMateria, String nombre, Short cuatrimestre, int numUnidades) {

    public static ResponseMateriaDTO from(Materia m) {
        return new ResponseMateriaDTO(m.getId(), m.getNombre(), m.getCuatrimestre(), m.getUnidades());
    }
}