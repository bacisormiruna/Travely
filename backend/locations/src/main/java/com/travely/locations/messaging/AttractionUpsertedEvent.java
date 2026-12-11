package com.travely.locations.messaging;

public record AttractionUpsertedEvent(
        Long attractionId,
        String name,
        String locationName
) {}
