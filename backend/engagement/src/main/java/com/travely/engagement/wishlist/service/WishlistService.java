package com.travely.engagement.wishlist.service;

import com.travely.engagement.attraction.repository.KnownAttractionRepository;
import com.travely.engagement.common.PageResponse;
import com.travely.engagement.exceptions.ResourceNotFoundException;
import com.travely.engagement.wishlist.dtos.WishlistItemResponse;
import com.travely.engagement.wishlist.mappers.WishlistMapper;
import com.travely.engagement.wishlist.repository.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final KnownAttractionRepository knownAttractionRepository;
    private final WishlistMapper wishlistMapper;

    @Transactional(readOnly = true)
    public PageResponse<WishlistItemResponse> getMyWishlist(Long userId, Pageable pageable) {
        var page = wishlistRepository.findByUserId(userId, pageable).map(wishlistMapper::toResponse);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public List<Long> getMyAttractionIds(Long userId) {
        return wishlistRepository.findAttractionIdsByUserId(userId);
    }

    @Transactional
    public void add(Long userId, Long attractionId) {
        if (!knownAttractionRepository.existsById(attractionId)) {
            throw new ResourceNotFoundException("Attraction with id %d not found".formatted(attractionId));
        }
        wishlistRepository.addIfMissing(userId, attractionId);
    }

    @Transactional
    public void remove(Long userId, Long attractionId) {
        wishlistRepository.removeByUserIdAndAttractionId(userId, attractionId);
    }
}
