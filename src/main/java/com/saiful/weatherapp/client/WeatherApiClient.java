package com.saiful.weatherapp.client;

import com.saiful.weatherapp.dto.WeatherApiResponse;
import com.saiful.weatherapp.exception.CityNotFoundException;
import com.saiful.weatherapp.exception.WeatherApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * Thin wrapper around the WeatherAPI.com "current weather" endpoint.
 * Docs: https://www.weatherapi.com/docs/
 */
@Slf4j
@Component
public class WeatherApiClient {

    private final RestClient restClient;
    private final String apiKey;
    private final String baseUrl;

    public WeatherApiClient(RestClient restClient,
                             @Value("${weather.api.key}") String apiKey,
                             @Value("${weather.api.base-url}") String baseUrl) {
        this.restClient = restClient;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
    }

    public WeatherApiResponse fetchCurrentWeather(String city) {
        try {
            return restClient.get()
                    .uri(baseUrl + "?key={key}&q={city}&aqi=no", apiKey, city)
                    .retrieve()
                    .body(WeatherApiResponse.class);
        } catch (HttpClientErrorException.BadRequest ex) {
            // WeatherAPI returns 400 when the city/location can't be resolved.
            throw new CityNotFoundException(city);
        } catch (Exception ex) {
            log.error("Failed to fetch weather data for city={}", city, ex);
            throw new WeatherApiException("Failed to fetch weather data from upstream provider", ex);
        }
    }
}
