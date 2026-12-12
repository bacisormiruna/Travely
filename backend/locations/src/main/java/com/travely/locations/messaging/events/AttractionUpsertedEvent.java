package com.travely.locations.messaging.events;

public record AttractionUpsertedEvent(
        Long attractionId,
        String name,
        String locationName
) {}
