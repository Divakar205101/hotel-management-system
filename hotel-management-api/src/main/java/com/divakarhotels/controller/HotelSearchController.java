package com.divakarhotels.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.divakarhotels.dto.response.HotelSearchResponse;
import com.divakarhotels.service.HotelSearchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/hotels", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Hotels", description = "City-based hotel search APIs")
public class HotelSearchController {

    private final HotelSearchService hotelSearchService;

    @GetMapping("/search")
    @Operation(summary = "Search active hotels by city and stay requirements")
    public List<HotelSearchResponse> search(
            @RequestParam Long cityId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam Integer guests,
            @RequestParam(defaultValue = "1") Integer rooms) {
        return hotelSearchService.search(cityId, checkIn, checkOut, guests, rooms);
    }
}
