package com.divakarhotels.exceptionhandler;

public class HotelNotFoundException extends RuntimeException {

    public HotelNotFoundException(Long hotelId) {
        super("Hotel not found with id: " + hotelId);
    }
}
