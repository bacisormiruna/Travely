package com.travely.locations.messaging.sync;

import com.travely.locations.entities.attractions.Attraction;
import com.travely.locations.messaging.events.AttractionUpsertedEvent;
import com.travely.locations.messaging.publisher.AttractionEventPublisher;
import com.travely.locations.repository.AttractionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AttractionSyncOnStartup implements ApplicationRunner {

    private final AttractionRepository attractionRepository;
    private final AttractionEventPublisher publisher;

    @Override
    @Transactional(readOnly = true)
    public void run(ApplicationArguments args) {
        List<Attraction> attractions = attractionRepository.findAll();

        attractions.forEach(a -> publisher.publishUpserted(new AttractionUpsertedEvent(
                a.getId(), a.getName(), a.getLocation().getName())));

        log.info("Startup sync: published {} attractions", attractions.size());
    }
}
