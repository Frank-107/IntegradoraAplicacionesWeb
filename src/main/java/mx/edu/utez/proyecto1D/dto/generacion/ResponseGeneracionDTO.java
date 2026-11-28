package mx.edu.utez.proyecto1D.dto.generacion;

import mx.edu.utez.proyecto1D.model.carrera.Carrera;
import mx.edu.utez.proyecto1D.model.generacion.Generacion;

import java.util.Date;

public record ResponseGeneracionDTO(Long id, String nombre, Date fechaInicio, CarreraInfo carrera) {

    public record CarreraInfo(Long id, String nombre, String clave, Integer numCuatrimestres) {
        public static CarreraInfo from(Carrera c) {
            if (c == null) return null;
            return new CarreraInfo(c.getId(), c.getNombre(), c.getClave(), c.getNum_Cuatrimestres());
        }
    }

    public static ResponseGeneracionDTO from(Generacion g) {
        if (g == null) return null;
        return new ResponseGeneracionDTO(g.getId_generacion(), g.getNombre(), g.getFehca_inicio(),
                CarreraInfo.from(g.getCarrera()));
    }
}