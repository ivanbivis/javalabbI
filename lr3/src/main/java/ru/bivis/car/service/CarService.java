package ru.bivis.car.service;

import java.util.List;
import ru.bivis.car.entity.CarEntity;

public interface CarService {
    int save(String model, int year);
    CarEntity findById(int id);
    CarEntity findByField(String model);
    List<CarEntity> findAll();
    void update(CarEntity car);
    void deleteById(int id);
}
