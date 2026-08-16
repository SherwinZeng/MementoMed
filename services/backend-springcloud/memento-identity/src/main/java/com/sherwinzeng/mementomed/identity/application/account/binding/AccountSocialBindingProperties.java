package com.sherwinzeng.mementomed.identity.application.account.binding;

import java.time.Duration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Runtime properties for authenticated social account binding tickets.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "memento.identity.account-social-binding")
public class AccountSocialBindingProperties {
    private Duration ticketTtl = Duration.ofMinutes(5);
    private String redisKeyPrefix = "memento-med:identity:account-social-binding:";
}
