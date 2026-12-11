package com.travely.engagement.messaging.event;

public record AttractionUpsertedEvent(
        Long attractionId,
        String name,
        String locationName
) {}
