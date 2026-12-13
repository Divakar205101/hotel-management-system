package com.divakarhotels.service;

import com.divakarhotels.dto.response.RoomDetailsResponse;

public interface RoomService {

    RoomDetailsResponse getRoomTypeDetails(Long roomTypeId);
}
