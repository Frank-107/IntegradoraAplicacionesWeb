package mx.edu.utez.proyecto1D.dto.profesor;

import mx.edu.utez.proyecto1D.model.materia.Materia;

public record ResponseMateriaDTO(Long idMateria, String nombre, Short cuatrimestre, Short numUnidades) {

    public static ResponseMateriaDTO from(Materia m) {
        return new ResponseMateriaDTO(m.getIdMateria(), m.getNombre(), m.getCuatrimestre(), m.getNumUnidades());
    }
}