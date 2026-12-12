package com.travely.engagement.wishlist.dtos;

import java.time.LocalDateTime;

public record WishlistItemResponse(
        Long attractionId,
        String attractionName,
        String locationName,
        LocalDateTime addedAt
) {}
