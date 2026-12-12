package com.travely.engagement.wishlist.mappers;

import com.travely.engagement.wishlist.dtos.WishlistItemResponse;
import com.travely.engagement.wishlist.entities.WishlistItem;
import org.springframework.stereotype.Component;

@Component
public class WishlistMapper {

    public WishlistItemResponse toResponse(WishlistItem item) {
        return new WishlistItemResponse(
                item.getAttraction().getAttractionId(),
                item.getAttraction().getName(),
                item.getAttraction().getLocationName(),
                item.getCreatedAt()
        );
    }
}
