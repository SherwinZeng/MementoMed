package com.sherwinzeng.mementomed.identity.application.auth.dev;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Runtime properties for development-only identity login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "memento.identity.dev-login")
public class DevLoginProperties {
    private boolean enabled;

    private String publicUserId = "usr_dev_mingming";

    private String displayName = "Memento Med Dev Learner";
}
