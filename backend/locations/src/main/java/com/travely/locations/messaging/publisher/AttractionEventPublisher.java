package com.travely.locations.messaging.publisher;

import com.travely.locations.messaging.config.RabbitConfig;
import com.travely.locations.messaging.events.AttractionDeletedEvent;
import com.travely.locations.messaging.events.AttractionUpsertedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class AttractionEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onUpserted(AttractionUpsertedEvent event) {
        publishUpserted(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onDeleted(AttractionDeletedEvent event) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ATTRACTION_DELETED_KEY, event);
        log.info("Published AttractionDeleted for id {}", event.attractionId());
    }

    public void publishUpserted(AttractionUpsertedEvent event) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ATTRACTION_UPSERTED_KEY, event);
        log.info("Published AttractionUpserted for id {}", event.attractionId());
    }
}
