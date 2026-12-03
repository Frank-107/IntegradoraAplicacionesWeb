package mx.edu.utez.proyecto1D.service.materia;

import jakarta.transaction.Transactional;
import mx.edu.utez.proyecto1D.dto.RequestMateriaDTO;
import mx.edu.utez.proyecto1D.dto.UpdateMateriaDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomNotFoundException;
import mx.edu.utez.proyecto1D.model.carrera.Carrera;
import mx.edu.utez.proyecto1D.model.materia.Materia;
import mx.edu.utez.proyecto1D.model.profesor.Profesor;
import mx.edu.utez.proyecto1D.repository.materia.MateriaRepository;
import mx.edu.utez.proyecto1D.repository.profesor.ProfesorRepository;
import mx.edu.utez.proyecto1D.repository.calificacion.CalificacionRepository;
import mx.edu.utez.proyecto1D.repository.carrera.CarreraRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class MateriaService {

    private final MateriaRepository materiaRepository;
    private final ProfesorRepository profesorRepository;
    private final CarreraRepository carreraRepository;
    private final CalificacionRepository calificacionRepository;

    public MateriaService(MateriaRepository materiaRepository,
                          ProfesorRepository profesorRepository,
                          CarreraRepository carreraRepository,
                          CalificacionRepository calificacionRepository) {
        this.materiaRepository = materiaRepository;
        this.profesorRepository = profesorRepository;
        this.carreraRepository = carreraRepository;
        this.calificacionRepository = calificacionRepository;
    }

    public Materia addMateria(RequestMateriaDTO payload) {
        Profesor profesor = profesorRepository.findById(payload.getIdProfesor())
                .orElseThrow(() -> new CustomNotFoundException("El Profesor con id " + payload.getIdProfesor() + " no existe"));

        Carrera carrera = carreraRepository.findById(payload.getIdCarrera())
                .orElseThrow(() -> new CustomNotFoundException("La Carrera con id " + payload.getIdCarrera() + " no existe"));

        Integer totalCuatrimestres = carrera.getNum_Cuatrimestres();
        if (payload.getCuatrimestre() == null || payload.getCuatrimestre() < 1
                || (totalCuatrimestres != null && payload.getCuatrimestre() > totalCuatrimestres)) {
            throw new CustomBadRequestException("El cuatrimestre debe estar entre 1 y " + totalCuatrimestres);
        }

        Materia materia = new Materia();
        materia.setProfesor(profesor);
        materia.setCarrera(carrera);
        materia.setNombre(payload.getNombre());
        materia.setCuatrimestre(payload.getCuatrimestre());
        materia.setUnidades(payload.getNumUnidades());

        return materiaRepository.save(materia);
    }

    public List<Materia> findAll(Long idCarrera, Short cuatrimestre) {
        if (idCarrera != null && cuatrimestre != null) {
            return materiaRepository.findByCarrera_IdAndCuatrimestre(idCarrera, cuatrimestre);
        }
        if (idCarrera != null) {
            return materiaRepository.findByCarrera_Id(idCarrera);
        }
        if (cuatrimestre != null) {
            return materiaRepository.findByCuatrimestre(cuatrimestre);
        }
        return materiaRepository.findAll();
    }

    public Materia getById(Long id) {
        return materiaRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La Materia con id " + id + " no existe"));
    }

    public Materia update(Long id, UpdateMateriaDTO payload) {
        Materia materia = materiaRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La Materia con id " + id + " no existe"));

        Profesor profesor = profesorRepository.findById(payload.getIdProfesor())
                .orElseThrow(() -> new CustomNotFoundException("El Profesor con id " + payload.getIdProfesor() + " no existe"));

        materia.setNombre(payload.getNombre());
        materia.setUnidades(payload.getNumUnidades());
        materia.setProfesor(profesor);

        return materiaRepository.save(materia);
    }

    public void delete(Long id) {
        Materia materia = materiaRepository.findById(id)
                .orElseThrow(() -> new CustomNotFoundException("La Materia con id " + id + " no existe"));

        if (calificacionRepository.existsByMateria_Id(id)) {
            throw new CustomBadRequestException("No se puede eliminar la materia porque ya tiene calificaciones registradas");
        }

        materiaRepository.delete(materia);
    }

    public Materia cambiarProfesor(Long idMateria, Long idProfesor) {
        Materia materia = materiaRepository.findById(idMateria)
                .orElseThrow(() -> new CustomNotFoundException("La Materia con id " + idMateria + " no existe"));

        Profesor profesor = profesorRepository.findById(idProfesor)
                .orElseThrow(() -> new CustomNotFoundException("El Profesor con id " + idProfesor + " no existe"));

        materia.setProfesor(profesor);
        return materiaRepository.save(materia);
    }
}