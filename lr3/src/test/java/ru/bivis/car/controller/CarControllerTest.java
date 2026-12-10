package ru.bivis.car.controller;

import ru.bivis.car.service.CarService;
import ru.bivis.car.exception.CarNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = CarController.class)
class CarControllerTest {
    @Autowired
    private WebApplicationContext context;
    @MockitoBean
    private CarService service;

    @Test
    void missingCarReturns404() throws Exception {
        when(service.findById(99)).thenThrow(new CarNotFoundException(99));
        MockMvcBuilders.standaloneSetup(context.getBean(CarController.class)).build()
                .perform(get("/cars/99")).andExpect(status().isNotFound());
    }

    @Test
    void createReturnsId() throws Exception {
        when(service.save("Golf", 2019)).thenReturn(7);
        MockMvcBuilders.standaloneSetup(context.getBean(CarController.class)).build()
                .perform(post("/cars").contentType("application/json")
                        .content("{\"model\":\"Golf\",\"year\":2019}"))
                .andExpect(status().isCreated()).andExpect(content().string("7"));
    }
}
