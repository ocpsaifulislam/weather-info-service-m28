package com.saiful.weatherapp.exception;

public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException(String city) {
        super("No weather data found for city: " + city);
    }
}
