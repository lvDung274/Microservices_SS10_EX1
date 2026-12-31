package com.example.pharmacyservice.models.services.impl;

import com.example.pharmacyservice.models.dto.req.MedicineReq;
import com.example.pharmacyservice.models.dto.req.NotificationReq;
import com.example.pharmacyservice.models.dto.req.PriceReq;
import com.example.pharmacyservice.models.dto.req.StockReq;
import com.example.pharmacyservice.models.dto.req.StockType;
import com.example.pharmacyservice.models.entities.Medicine;
import com.example.pharmacyservice.models.repositories.MedicineRepository;
import com.example.pharmacyservice.models.services.MedicineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements MedicineService {
    private final MedicineRepository medicineRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Bean
    public NewTopic stockEventsTopic() {
        return TopicBuilder.name("medicine-stock-events").partitions(3).replicas(1).build();
    }
    @Bean
    public NewTopic priceUpdatesTopic() {
        return TopicBuilder.name("medicine-price-updates").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic notificationsTopic() {
        return TopicBuilder.name("pharmacy-notifications").partitions(2).replicas(1).build();
    }

    @Override
    public Medicine create(MedicineReq req) {
        return medicineRepository.save(
                Medicine.builder()
                        .name(req.name())
                        .quantity(req.quantity())
                        .price(req.price())
                        .build()
        );
    }

    @Override
    public Medicine changeStock(Long id, StockReq req) {
        Medicine medicine = findById(id);
        int delta = req.type() == StockType.IMPORT ? req.quantity() : -req.quantity();
        int remaining = medicine.getQuantity() + delta;
        if (remaining < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Not enough stock");
        }
        medicine.setQuantity(remaining);
        Medicine saved = medicineRepository.save(medicine);

        // thực hiện hành động producer gửi vào kafka
        send("medicine-stock-events",
                String.valueOf(id),
                req.type() + " medicineId=" + id + ", quantity=" + req.quantity() + ", remaining=" + remaining);

        return saved;
    }

    @Override
    public Medicine updatePrice(Long id, PriceReq req) {
        Medicine medicine = findById(id);
        medicine.setPrice(req.price());
        Medicine saved = medicineRepository.save(medicine);

        send("medicine-price-updates",
                String.valueOf(id),
                "medicineId=" + id + ", newPrice=" + req.price());

        return saved;
    }

    @Override
    public void sendNotification(NotificationReq req) {
        send("pharmacy-notifications", req.email(), req.email());
    }

    private Medicine findById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Medicine not found"));
    }

    private void send(String topic, String key, String value) {
        kafkaTemplate.send(topic, key, value)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Không thể gửi được thông tin đi");
                    } else {
                        log.info("topic={}, partition={}, offset={}",
                                topic,
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset()
                        );
                    }
                });
    }
}
