package com.example.arkaproductapplication.application.service;


import com.example.arkaproductapplication.infraestructure.persistence.entity.OutboxEventEntity;
import com.example.arkaproductapplication.infraestructure.persistence.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxPublisherService {

    private final OutboxEventRepository outboxRepo;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 10000) // cada 10 segundos
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEventEntity> pendingEvents =
                outboxRepo.findTop20ByStatusOrderByCreatedAtAsc(OutboxEventEntity.Status.PENDING);

        for (OutboxEventEntity event : pendingEvents) {
            try {
                rabbitTemplate.convertAndSend("product.events.exchange", event.getEventType(), event.getPayload());
                event.setStatus(OutboxEventEntity.Status.PROCESSED);
                event.setProcessedAt(Instant.now());
                outboxRepo.save(event);
                log.info("Evento publicado: {}", event.getEventType());
            } catch (Exception e) {
                event.setStatus(OutboxEventEntity.Status.FAILED);
                outboxRepo.save(event);
                log.error("Error al publicar evento {}", event.getId(), e);
            }
        }
    }
}
