package com.saiful.weatherapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "weather.api.key=dummy-test-key"
})
class WeatherControllerValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void missingCityParamReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/weather"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void blankCityReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/weather").param("city", "   "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidCityCharactersReturnBadRequest() throws Exception {
        mockMvc.perform(get("/api/weather").param("city", "Dhaka123!"))
                .andExpect(status().isBadRequest());
    }
}
