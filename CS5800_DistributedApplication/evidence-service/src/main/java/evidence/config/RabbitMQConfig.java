//CS5800 - FINAL - DISTRIBUTED APPLICATION
//RAJ AHIR - 019330454

package evidence.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public DirectExchange evidenceExchange() {
        return new DirectExchange("evidence.exchange", true, false);
    }

    @Bean
    public Queue evidenceQueue() {
        return new Queue("evidence.queue", true);
    }

    @Bean
    public Binding evidenceBinding(
            Queue evidenceQueue,
            DirectExchange evidenceExchange
    ) {
        return BindingBuilder
                .bind(evidenceQueue)
                .to(evidenceExchange)
                .with("evidence.event");
    }

    // Convert Java events into JSON messages.
    @Bean
    public MessageConverter jsonMessageConverter(
            ObjectMapper objectMapper
    ) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    // Configure RabbitTemplate to use JSON conversion.
    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            MessageConverter jsonMessageConverter
    ) {
        RabbitTemplate rabbitTemplate =
                new RabbitTemplate(connectionFactory);

        rabbitTemplate.setMessageConverter(jsonMessageConverter);

        return rabbitTemplate;
    }
}
