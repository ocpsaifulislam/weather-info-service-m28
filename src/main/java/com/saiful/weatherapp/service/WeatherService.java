package com.saiful.weatherapp.service;

import com.saiful.weatherapp.client.WeatherApiClient;
import com.saiful.weatherapp.dto.WeatherApiResponse;
import com.saiful.weatherapp.dto.WeatherResponseDto;
import com.saiful.weatherapp.entity.WeatherData;
import com.saiful.weatherapp.repository.WeatherDataRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
public class WeatherService {

    private final WeatherDataRepository repository;
    private final WeatherApiClient weatherApiClient;
    private final long ttlSeconds;

    public WeatherService(WeatherDataRepository repository,
                           WeatherApiClient weatherApiClient,
                           @Value("${weather.cache.ttl-seconds:60}") long ttlSeconds) {
        this.repository = repository;
        this.weatherApiClient = weatherApiClient;
        this.ttlSeconds = ttlSeconds;
    }

    @Transactional
    public WeatherResponseDto getWeather(String city) {
        String normalizedCity = city.trim();

        Optional<WeatherData> existing = repository.findByCityIgnoreCase(normalizedCity);

        if (existing.isPresent() && isFresh(existing.get().getLastFetchedAt())) {
            log.info("Serving weather for '{}' from local storage (fresh within {}s)", normalizedCity, ttlSeconds);
            return toDto(existing.get(), "CACHE");
        }

        log.info("Fetching live weather for '{}' from WeatherAPI", normalizedCity);
        WeatherApiResponse apiResponse = weatherApiClient.fetchCurrentWeather(normalizedCity);

        WeatherData saved = upsert(existing, normalizedCity, apiResponse);
        return toDto(saved, "LIVE");
    }

    private boolean isFresh(Instant lastFetchedAt) {
        return lastFetchedAt != null
                && Instant.now().isBefore(lastFetchedAt.plusSeconds(ttlSeconds));
    }

    private WeatherData upsert(Optional<WeatherData> existing, String city, WeatherApiResponse apiResponse) {
        WeatherData entity = existing.orElseGet(WeatherData::new);

        entity.setCity(city);
        entity.setLatitude(apiResponse.getLocation().getLat());
        entity.setLongitude(apiResponse.getLocation().getLon());
        entity.setTemperatureCelsius(apiResponse.getCurrent().getTempC());
        entity.setWindKmh(apiResponse.getCurrent().getWindKph());
        entity.setHumidity(apiResponse.getCurrent().getHumidity());
        entity.setLastFetchedAt(Instant.now());

        return repository.save(entity);
    }

    private WeatherResponseDto toDto(WeatherData data, String source) {
        return WeatherResponseDto.builder()
                .city(data.getCity())
                .latitude(data.getLatitude())
                .longitude(data.getLongitude())
                .temperatureCelsius(data.getTemperatureCelsius())
                .windKmh(data.getWindKmh())
                .humidity(data.getHumidity())
                .source(source)
                .build();
    }
}
