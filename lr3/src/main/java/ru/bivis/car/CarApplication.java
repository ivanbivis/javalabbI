package ru.bivis.car;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import ru.bivis.car.repository.*;
import javax.sql.DataSource;

@SpringBootApplication
public class CarApplication {
    public static void main(String[] args) {
        SpringApplication.run(CarApplication.class, args);
    }

    @Bean
    CarRepository carRepository(DataSource dataSource) {
        return new CarRepositoryJdbc(dataSource);
    }
}
