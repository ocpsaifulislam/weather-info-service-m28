package com.saiful.weatherapp.controller;

import com.saiful.weatherapp.dto.WeatherResponseDto;
import com.saiful.weatherapp.service.WeatherService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Validated
public class WeatherController {

    private final WeatherService weatherService;

    /**
     * GET /api/weather?city=Dhaka
     * Returns current weather (lat, lon, temperature in C, wind in km/h, humidity) for the given city.
     * Serves from local storage if the data was fetched within the last minute, otherwise
     * calls WeatherAPI.com, persists the result, then returns it.
     */
    @GetMapping("/api/weather")
    public ResponseEntity<WeatherResponseDto> getWeather(
            @RequestParam
            @NotBlank(message = "city must not be blank")
            @Pattern(regexp = "^[a-zA-Z\\s\\-']+$", message = "city must contain only letters, spaces or hyphens")
            String city) {

        return ResponseEntity.ok(weatherService.getWeather(city));
    }
}
