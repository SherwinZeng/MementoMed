package com.sherwinzeng.mementomed.identity.infrastructure.alipay;

import org.springframework.boot.context.properties.ConfigurationProperties;

import lombok.Getter;
import lombok.Setter;

/**
 * Configuration properties for Alipay sandbox login.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "memento.identity.social-login.alipay")
public class AlipayLoginProperties {
    private boolean enabled = true;
    private boolean sandbox = true;
    private String appId;
    private String gateway = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";
    private String publicKey;
    private String privateKey;
    private String privateKeyPath;
    private String charset = "UTF-8";
    private String format = "json";
    private String signType = "RSA2";
}
