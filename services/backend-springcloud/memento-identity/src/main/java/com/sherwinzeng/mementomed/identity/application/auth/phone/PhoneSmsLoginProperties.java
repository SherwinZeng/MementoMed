package com.sherwinzeng.mementomed.identity.application.auth.phone;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Runtime properties for phone SMS verification login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "memento.identity.phone-login")
public class PhoneSmsLoginProperties {
    private boolean enabled = true;

    private int sendIntervalSeconds = 60;

    private int codeValidMinutes = 5;

    private boolean debugCodeInResponse = false;

    private String smsCodeKeyPrefix = "memento-med:identity:phone:sms-code:";

    private String smsLockKeyPrefix = "memento-med:identity:phone:sms-lock:";

    private String displayName = "Memento Med Learner";

    private Aliyun aliyun = new Aliyun();

    /**
     * Aliyun phone number authentication properties reused from the earlier cardiology-cloud login flow.
     *
     * @author Sherwin Zeng <zengxiangruiit@gmail.com>
     */
    @Getter
    @Setter
    public static class Aliyun {
        private String accessKeyId = "";

        private String accessKeySecret = "";

        private String endpoint = "dypnsapi.aliyuncs.com";

        private String signName = "";

        private String templateCode = "100001";

        private String bindNewPhoneTemplateCode = "100004";

        private String verifyPhoneBindingTemplateCode = "100005";
    }
}
