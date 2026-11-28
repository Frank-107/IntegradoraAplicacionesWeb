package mx.edu.utez.proyecto1D.service.carrera;

import jakarta.transaction.Transactional;
import mx.edu.utez.proyecto1D.dto.carrera.RequestCarreraDTO;
import mx.edu.utez.proyecto1D.exception.customExceptions.CustomBadRequestException;
import mx.edu.utez.proyecto1D.model.carrera.Carrera;
import mx.edu.utez.proyecto1D.repository.carrera.CarreraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CarreraService {

    private final CarreraRepository carreraRepository;

    @Autowired
    public CarreraService(CarreraRepository carreraRepository) {
        this.carreraRepository = carreraRepository;
    }

    @Transactional()
    public List<Carrera> findAll() {
        return carreraRepository.findAll();
    }

    @Transactional()
    public Carrera findById(Long id) {
        return carreraRepository.findById(id).orElse(null);
    }

    @Transactional
    public Carrera save(RequestCarreraDTO dto) {
        String claveLimpia = dto.getClave().trim().toUpperCase();
        if (carreraRepository.existsByClave(claveLimpia)) {
            throw new CustomBadRequestException("Ya existe una carrera con la clave: " + claveLimpia);
        }

        Carrera carrera = new Carrera();
        carrera.setNombre(dto.getNombre().trim());
        carrera.setClave(claveLimpia);
        carrera.setNum_Cuatrimestres(dto.getNumCuatrimestres());
        return carreraRepository.save(carrera);
    }

    public void deleteById(Long id) {
        carreraRepository.deleteById(id);
    }

    @Transactional
    public Carrera getById(Long id) {

        Optional<Carrera> carreraOptional = carreraRepository.findById(id);

        if(carreraOptional.isEmpty()){
            throw new CustomBadRequestException("No existe el carrera con el id: " + id);
        }

        //Carrera carrera = carreraRepository.findById(id).orElseThrow(()->{return new CustomBadRequestException("No existe el carrera con el id: " + id);});

        return carreraOptional.get();
    }

    @Transactional
    public Carrera update(Long id, RequestCarreraDTO dto) {
        Carrera carrera = carreraRepository.findById(id)
                .orElseThrow(() -> new CustomBadRequestException("No existe la carrera con el id: " + id));

        carrera.setNombre(dto.getNombre());
        carrera.setClave(dto.getClave().toUpperCase());
        carrera.setNum_Cuatrimestres(dto.getNumCuatrimestres());

        return carreraRepository.save(carrera);
    }
}