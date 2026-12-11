//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package audit.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "evidence.exchange";
    public static final String QUEUE_NAME = "evidence.queue";
    public static final String ROUTING_KEY = "evidence.event";

    @Bean
    public DirectExchange evidenceExchange() {
        return new DirectExchange(EXCHANGE_NAME, true, false);
    }

    @Bean
    public Queue evidenceQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    public Binding evidenceBinding(
            Queue evidenceQueue,
            DirectExchange evidenceExchange
    ) {
        return BindingBuilder
                .bind(evidenceQueue)
                .to(evidenceExchange)
                .with(ROUTING_KEY);
    }

    // Convert RabbitMQ JSON messages into Java objects.
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
