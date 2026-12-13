package com.divakarhotels.exceptionhandler;

public class RoomTypeNotFoundException extends RuntimeException {

    public RoomTypeNotFoundException(Long roomTypeId) {
        super("Room type not found with id: " + roomTypeId);
    }
}
