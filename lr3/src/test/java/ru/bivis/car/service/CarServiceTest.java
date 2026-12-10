package ru.bivis.car.service;

import ru.bivis.car.exception.CarNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import ru.bivis.car.entity.CarEntity;
import ru.bivis.car.repository.CarRepository;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CarServiceTest {
    private final CarRepository repository = mock(CarRepository.class);
    private final CarService service = new CarServiceImpl(repository);
    private final CarEntity car = new CarEntity(7, "Golf", 2019);

    @Test
    void savesFieldsAndReturnsGeneratedId() {
        when(repository.save(new CarEntity("Golf", 2019))).thenReturn(7);
        assertEquals(7, service.save("Golf", 2019));
    }

    @Test
    void findsById() {
        when(repository.findById(7)).thenReturn(Optional.of(car));
        assertEquals(car, service.findById(7));
    }

    @Test
    void rejectsMissingId() {
        assertThrows(CarNotFoundException.class, () -> service.findById(7));
    }

    @Test
    void findsByModel() {
        when(repository.findByField("Golf")).thenReturn(Optional.of(car));
        assertEquals(car, service.findByField("Golf"));
    }

    @Test
    void rejectsMissingModel() {
        assertThrows(CarNotFoundException.class, () -> service.findByField("Golf"));
    }

    @Test
    void listsCars() {
        when(repository.findAll()).thenReturn(List.of(car));
        assertEquals(List.of(car), service.findAll());
    }

    @Test
    void listsEmptyRepository() {
        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void updatesExistingCar() {
        when(repository.update(car)).thenReturn(true);
        service.update(car);
        verify(repository).update(car);
    }

    @Test
    void rejectsMissingUpdateTarget() {
        assertThrows(CarNotFoundException.class, () -> service.update(car));
    }

    @Test
    void rejectsUpdateWithoutId() {
        assertThrows(CarNotFoundException.class, () -> service.update(new CarEntity("Golf", 2019)));
        verifyNoInteractions(repository);
    }

    @Test
    void deletesById() {
        service.deleteById(7);
        verify(repository).deleteById(7);
    }
}
