package com.example.url_shortener.producer;

import com.example.url_shortener.event.UrlClickEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
public class UrlClickProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final ThreadPoolTaskExecutor executor;
    private final String topic;

    public UrlClickProducer(
      KafkaTemplate<String, String> kafkaTemplate,
      ObjectMapper objectMapper,
      @Qualifier("clickExecutor")
      ThreadPoolTaskExecutor executor,
      @Value("${app.kafka.topics.click-event}")
      String topic
    ){
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.executor = executor;
        this.topic = topic;
    }

    public void publish(UrlClickEvent event){
        try{
            executor.execute(()-> sendEvent(event));
        }catch (TaskRejectedException exception){
            log.warn("Click event rejected by executor: {}", event.eventUuid(), exception);
        }
    }

    private void sendEvent(UrlClickEvent event){
        try {
            String payload = objectMapper.writeValueAsString(event);

            kafkaTemplate
                    .send(topic, event.shortCode(), payload)
                    .whenComplete((result, exception) -> {
                        if (exception != null) {
                            log.error("Failed to publish click event: {}", event.eventUuid(), exception);
                        } else {
                            log.debug("Click event published: {}", event.eventUuid());
                        }
                    });
        }catch(Exception exception){
            log.error("Click event publication failed: {}", event.eventUuid(), exception);
        }
    }
}
