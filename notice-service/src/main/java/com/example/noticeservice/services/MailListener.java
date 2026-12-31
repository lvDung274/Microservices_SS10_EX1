package com.example.noticeservice.services;

import com.example.noticeservice.events.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MailListener {
    private final MailService mailService;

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

    // concurrency = số partition: mỗi partition có 1 thread xử lý
    @KafkaListener(
            topics = "medicine-stock-events",
            groupId = "stock-group",
            concurrency = "3"
    )
    public void stockListener(OrderEvent event) {
        log.info("[STOCK] orderId={}, medicineId={}, quantity={}, timestamp={}",
                event.orderId(), event.medicineId(), event.quantity(), event.timestamp());
    }

    @KafkaListener(
            topics = "medicine-price-updates",
            groupId = "price-group"
    )
    public void priceListener(String message) {
        log.info("[PRICE] {}", message);
    }

    @KafkaListener(
            topics = "pharmacy-notifications",
            groupId = "notify-group",
            concurrency = "2"
    )
    public void mailListener(String email) {
        mailService.sendTextMail(email, "Thông báo từ nhà thuốc", "Cảm ơn bạn đã tin tưởng và sử dụng dịch vụ");
    }
}
