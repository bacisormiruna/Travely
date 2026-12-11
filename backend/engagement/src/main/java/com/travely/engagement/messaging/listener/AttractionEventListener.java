package com.travely.engagement.messaging.listener;

import com.travely.engagement.attraction.KnownAttraction;
import com.travely.engagement.attraction.repository.KnownAttractionRepository;
import com.travely.engagement.messaging.RabbitConfig;
import com.travely.engagement.messaging.event.AttractionDeletedEvent;
import com.travely.engagement.messaging.event.AttractionUpsertedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class AttractionEventListener {

    private final KnownAttractionRepository knownAttractionRepository;

    @RabbitListener(queues = RabbitConfig.ATTRACTION_UPSERTED_QUEUE)
    @Transactional
    public void onAttractionUpserted(AttractionUpsertedEvent event) {
        KnownAttraction attraction = knownAttractionRepository.findById(event.attractionId())
                .orElseGet(() -> {
                    KnownAttraction created = new KnownAttraction();
                    created.setAttractionId(event.attractionId());
                    return created;
                });

        attraction.setName(event.name());
        attraction.setLocationName(event.locationName());
        knownAttractionRepository.save(attraction);

        log.info("Synced attraction {} ({})", event.attractionId(), event.name());
    }

    @RabbitListener(queues = RabbitConfig.ATTRACTION_DELETED_QUEUE)
    @Transactional
    public void onAttractionDeleted(AttractionDeletedEvent event) {
        if (knownAttractionRepository.existsById(event.attractionId())) {
            knownAttractionRepository.deleteById(event.attractionId());
            log.info("Removed attraction {} (reviews and wishlist entries cascade)", event.attractionId());
        }
    }
}
