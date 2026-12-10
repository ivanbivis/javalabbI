package ru.bivis.car.exception;

public class CarNotFoundException extends RuntimeException {
    public CarNotFoundException(Object key) {
        super("Автомобиль не найден: " + key);
    }
}
