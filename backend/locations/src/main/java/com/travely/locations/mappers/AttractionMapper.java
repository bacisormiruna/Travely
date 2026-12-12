package com.travely.locations.mappers;

import com.travely.locations.dtos.attractions.AttractionResponse;
import com.travely.locations.entities.attractions.Attraction;
import org.springframework.stereotype.Component;

@Component
public class AttractionMapper {

    public AttractionResponse toResponse(Attraction attraction) {
        return new AttractionResponse(
                attraction.getId(),
                attraction.getName(),
                attraction.getDescription(),
                attraction.getCategory(),
                attraction.getLocation().getId(),
                attraction.getLocation().getName(),
                attraction.getLatitude(),
                attraction.getLongitude(),
                attraction.getEntryPrice(),
                attraction.getAudioFilePath() != null
        );
    }
}