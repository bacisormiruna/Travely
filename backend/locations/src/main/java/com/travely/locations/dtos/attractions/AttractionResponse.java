package com.travely.locations.dtos.attractions;

import com.travely.locations.enums.Category;

import java.math.BigDecimal;

public record AttractionResponse(
        Long id,
        String name,
        String description,
        Category category,
        Long locationId,
        String locationName,
        Double latitude,
        Double longitude,
        BigDecimal entryPrice,
        boolean hasAudio
) {}
