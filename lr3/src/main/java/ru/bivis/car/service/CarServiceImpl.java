package ru.bivis.car.service;

import ru.bivis.car.exception.CarNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import ru.bivis.car.entity.CarEntity;
import ru.bivis.car.repository.CarRepository;

@Service
public class CarServiceImpl implements CarService {
    private final CarRepository repository;

    public CarServiceImpl(CarRepository repository) {
        this.repository = repository;
    }

    @Override
    public int save(String model, int year) {
        return repository.save(new CarEntity(model, year));
    }

    @Override
    public CarEntity findById(int id) {
        return repository.findById(id).orElseThrow(() -> new CarNotFoundException(id));
    }

    @Override
    public CarEntity findByField(String model) {
        return repository.findByField(model).orElseThrow(() -> new CarNotFoundException(model));
    }

    @Override
    public List<CarEntity> findAll() {
        return repository.findAll();
    }

    @Override
    public void update(CarEntity car) {
        if (car.getId() == null || !repository.update(car)) {
            throw new CarNotFoundException(car.getId());
        }
    }

    @Override
    public void deleteById(int id) {
        repository.deleteById(id);
    }
}
