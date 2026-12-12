package com.travely.locations.service;

import com.travely.locations.common.PageResponse;
import com.travely.locations.dtos.attractions.AttractionRequest;
import com.travely.locations.dtos.attractions.AttractionResponse;
import com.travely.locations.entities.attractions.Attraction;
import com.travely.locations.enums.Category;
import com.travely.locations.exceptions.ResourceNotFoundException;
import com.travely.locations.entities.locations.Location;
import com.travely.locations.mappers.AttractionMapper;
import com.travely.locations.messaging.events.AttractionDeletedEvent;
import com.travely.locations.messaging.events.AttractionUpsertedEvent;
import com.travely.locations.repository.AttractionRepository;
import com.travely.locations.repository.LocationRepository;
import com.travely.locations.repository.specifications.AttractionSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AttractionService {

    private final AttractionRepository attractionRepository;
    private final LocationRepository locationRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final AttractionMapper attractionMapper;

    @Transactional(readOnly = true)
    public PageResponse<AttractionResponse> search(Long locationId, Category category, String name, Pageable pageable) {
        var spec = AttractionSpecifications.withFilters(locationId, category, name);
        var page = attractionRepository.findAll(spec, pageable).map(attractionMapper::toResponse);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public AttractionResponse findById(Long id) {
        return attractionMapper.toResponse(getAttractionOrThrow(id));
    }

    @Transactional
    public AttractionResponse create(AttractionRequest request) {
        Attraction attraction = new Attraction();
        applyRequest(attraction, request);
        Attraction saved = attractionRepository.save(attraction);
        publishUpserted(saved);
        return attractionMapper.toResponse(saved);
    }

    @Transactional
    public AttractionResponse update(Long id, AttractionRequest request) {
        Attraction attraction = getAttractionOrThrow(id);
        applyRequest(attraction, request);
        publishUpserted(attraction);                              // NOU
        return attractionMapper.toResponse(attraction);
    }

    @Transactional
    public void delete(Long id) {
        if (!attractionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Attraction with id %d not found".formatted(id));
        }
        attractionRepository.deleteById(id);
        eventPublisher.publishEvent(new AttractionDeletedEvent(id));
    }

    private Attraction getAttractionOrThrow(Long id) {
        return attractionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attraction with id %d not found".formatted(id)));
    }

    private Location getLocationOrThrow(Long locationId) {
        return locationRepository.findById(locationId)
                .orElseThrow(() -> new ResourceNotFoundException("Location with id %d not found".formatted(locationId)));
    }

    private void applyRequest(Attraction attraction, AttractionRequest request) {
        attraction.setName(request.name().trim());
        attraction.setDescription(request.description().trim());
        attraction.setCategory(request.category());
        attraction.setLocation(getLocationOrThrow(request.locationId()));
        attraction.setLatitude(request.latitude());
        attraction.setLongitude(request.longitude());
        attraction.setEntryPrice(request.entryPrice());
    }

    private void publishUpserted(Attraction attraction) {
        eventPublisher.publishEvent(new AttractionUpsertedEvent(
                attraction.getId(),
                attraction.getName(),
                attraction.getLocation().getName()
        ));
    }
}
