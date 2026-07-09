package com.saiful.weatherapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Shape returned to API clients.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherResponseDto {

    private String city;
    private Double latitude;
    private Double longitude;
    private Double temperatureCelsius;
    private Double windKmh;
    private Double humidity;
    private String source; // "CACHE" or "LIVE" - handy for grading/debugging
}
