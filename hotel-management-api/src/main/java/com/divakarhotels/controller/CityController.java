package com.divakarhotels.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.divakarhotels.dto.response.CityResponse;
import com.divakarhotels.service.CityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/cities", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Cities", description = "Active city lookup APIs")
public class CityController {

    private final CityService cityService;

    @GetMapping
    @Operation(summary = "Find active cities")
    public List<CityResponse> findCities(@RequestParam(required = false) String search) {
        return cityService.findActiveCities(search);
    }
}
