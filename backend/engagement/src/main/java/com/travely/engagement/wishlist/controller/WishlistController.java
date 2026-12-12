package com.travely.engagement.wishlist.controller;

import com.travely.engagement.common.PageResponse;
import com.travely.engagement.config.CurrentUser;
import com.travely.engagement.wishlist.dtos.WishlistItemResponse;
import com.travely.engagement.wishlist.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public PageResponse<WishlistItemResponse> getMyWishlist(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return wishlistService.getMyWishlist(CurrentUser.from(jwt).id(), pageable);
    }

    @GetMapping("/ids")
    public List<Long> getMyAttractionIds(@AuthenticationPrincipal Jwt jwt) {
        return wishlistService.getMyAttractionIds(CurrentUser.from(jwt).id());
    }

    @PutMapping("/{attractionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(@AuthenticationPrincipal Jwt jwt, @PathVariable Long attractionId) {
        wishlistService.add(CurrentUser.from(jwt).id(), attractionId);
    }

    @DeleteMapping("/{attractionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt, @PathVariable Long attractionId) {
        wishlistService.remove(CurrentUser.from(jwt).id(), attractionId);
    }
}
