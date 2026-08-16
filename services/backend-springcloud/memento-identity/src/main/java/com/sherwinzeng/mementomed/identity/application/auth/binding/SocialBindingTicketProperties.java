package com.sherwinzeng.mementomed.identity.application.auth.binding;

import java.time.Duration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Runtime settings for mandatory phone binding after first social login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "memento.identity.social-binding")
public class SocialBindingTicketProperties {
    private Duration ticketTtl = Duration.ofMinutes(5);

    private String redisKeyPrefix = "memento-med:identity:social-binding:";
}
