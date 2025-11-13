package com.example.notification_service.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaUtil {

    private final EmailUtil emailUtil;

    private final String logTopic = "log-topic";
    private final String sendEmailTopic = "send-email-topic";

    @Async
    @KafkaListener(topics = logTopic, groupId = "log-group")
    public void consume(String message) {
        log.info(message);
    }

    @Async
    @KafkaListener(topics = sendEmailTopic, groupId = "notification-group")
    public void consumeSendEmail(String message) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();

            Map<String, Object> map = objectMapper.readValue(message, new TypeReference<>() {});
            log.info(map.toString());

            emailUtil.sendEmailAccount((String) map.get("username"), (String) map.get("password"));
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
        }
    }
}
