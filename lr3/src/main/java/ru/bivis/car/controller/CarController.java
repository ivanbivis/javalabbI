package ru.bivis.car.controller;

import ru.bivis.car.service.CarService;
import ru.bivis.car.exception.CarNotFoundException;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.bivis.car.entity.CarEntity;

@RestController
@RequestMapping("/cars")
public class CarController {
    private final CarService service;

    public CarController(CarService service) {
        this.service = service;
    }

    public record CarRequestDto(String model, Integer year) {
        public CarRequestDto {
            if (model == null || model.isBlank() || model.length() > 255 || year == null) {
                throw new IllegalArgumentException("Укажите модель и год выпуска");
            }
        }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public int create(@RequestBody CarRequestDto request) {
        return service.save(request.model(), request.year());
    }

    @GetMapping("/{id}")
    public CarEntity find(@PathVariable int id) {
        return service.findById(id);
    }

    @GetMapping(params = "model")
    public CarEntity findByModel(@RequestParam String model) {
        return service.findByField(model);
    }

    @GetMapping
    public List<CarEntity> all() {
        return service.findAll();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable int id, @RequestBody CarRequestDto request) {
        service.update(new CarEntity(id, request.model(), request.year()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int id) {
        service.deleteById(id);
    }

    @ExceptionHandler(CarNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public void handleCarNotFound() {
    }
}
