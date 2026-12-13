package com.divakarhotels.exceptionhandler;

public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException(Long cityId) {
        super("Active city not found with id: " + cityId);
    }
}
