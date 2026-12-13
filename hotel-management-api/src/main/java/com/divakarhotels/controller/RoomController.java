package com.divakarhotels.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.divakarhotels.dto.response.RoomDetailsResponse;
import com.divakarhotels.service.RoomService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/rooms", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Rooms", description = "Hotel room details APIs")
public class RoomController {

    private final RoomService roomService;

    @GetMapping("/{roomTypeId}")
    @Operation(summary = "Get room type details")
    public RoomDetailsResponse getRoomTypeDetails(@PathVariable Long roomTypeId) {
        return roomService.getRoomTypeDetails(roomTypeId);
    }
}
