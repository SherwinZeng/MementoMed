package com.sherwinzeng.mementomed.identity.infrastructure.phone;

import java.util.Objects;

import com.aliyun.dypnsapi20170525.Client;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.sherwinzeng.mementomed.identity.application.auth.SocialLoginException;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneSmsLoginProperties;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationCodeSender;
import com.sherwinzeng.mementomed.identity.application.auth.phone.PhoneVerificationPurpose;
import com.sherwinzeng.mementomed.identity.domain.phone.PhoneNumber;
import com.sherwinzeng.mementomed.identity.infrastructure.aliyun.AliyunAccessKeyProperties;

/**
 * Sends phone verification codes through Aliyun phone number authentication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Component
public class AliyunPhoneVerificationCodeSender implements PhoneVerificationCodeSender {
    private static final String ALIYUN_SUCCESS_CODE = "OK";
    private static final long NUMERIC_CODE_TYPE = 1L;
    private static final long OVERWRITE_DUPLICATE_POLICY = 1L;
    private static final long ENABLE_AUTO_RETRY = 1L;
    private static final long VERIFICATION_CODE_LENGTH = 6L;

    private final PhoneSmsLoginProperties properties;
    private final AliyunAccessKeyProperties accessKeyProperties;

    @Autowired
    public AliyunPhoneVerificationCodeSender(
            PhoneSmsLoginProperties properties,
            AliyunAccessKeyProperties accessKeyProperties
    ) {
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.accessKeyProperties = Objects.requireNonNull(accessKeyProperties, "accessKeyProperties must not be null");
    }

    /**
     * Sends one verification code to the learner's phone number.
     *
     * @param phoneNumber normalized phone number
     * @param verificationCode generated verification code
     * @param phoneNumberHash protected phone hash for privacy-safe logs
     */
    @Override
    public void send(
            PhoneNumber phoneNumber,
            String verificationCode,
            String phoneNumberHash,
            PhoneVerificationPurpose purpose
    ) {
        PhoneSmsLoginProperties.Aliyun aliyun = properties.getAliyun();
        String templateCode = resolveTemplateCode(aliyun, purpose);
        validateAliyunProperties(aliyun, templateCode);
        try {
            Config config = new Config()
                    .setAccessKeyId(accessKeyProperties.getAccessKeyId().trim())
                    .setAccessKeySecret(accessKeyProperties.getAccessKeySecret().trim());
            config.endpoint = aliyun.getEndpoint().trim();
            Client client = new Client(config);
            long validSeconds = properties.getCodeValidMinutes() * 60L;
            SendSmsVerifyCodeRequest request = new SendSmsVerifyCodeRequest()
                    .setCountryCode("86")
                    .setPhoneNumber(phoneNumber.nationalNumber())
                    .setSignName(aliyun.getSignName().trim())
                    .setTemplateCode(templateCode)
                    .setTemplateParam("{\"code\":\"" + verificationCode + "\",\"min\":\""
                            + properties.getCodeValidMinutes() + "\"}")
                    .setValidTime(validSeconds)
                    .setInterval((long) properties.getSendIntervalSeconds())
                    .setCodeLength(VERIFICATION_CODE_LENGTH)
                    .setCodeType(NUMERIC_CODE_TYPE)
                    .setDuplicatePolicy(OVERWRITE_DUPLICATE_POLICY)
                    .setAutoRetry(ENABLE_AUTO_RETRY)
                    .setReturnVerifyCode(false);
            SendSmsVerifyCodeResponse response = client.sendSmsVerifyCodeWithOptions(request, new RuntimeOptions());
            if (response == null || response.getBody() == null
                    || !ALIYUN_SUCCESS_CODE.equals(response.getBody().getCode())) {
                String message = response != null && response.getBody() != null
                        ? response.getBody().getCode() + ": " + response.getBody().getMessage()
                        : "Aliyun phone number authentication returned an empty response.";
                throw new SocialLoginException(
                        "PHONE_SMS_SEND_FAILED",
                        "Aliyun phone number authentication send failed: " + message
                );
            }
            log.info(
                    "Memento Med phone authentication code sent. purpose={}, phoneHashPrefix={}, ttl={}s",
                    purpose,
                    phoneNumberHash.substring(0, Math.min(12, phoneNumberHash.length())),
                    validSeconds
            );
        } catch (SocialLoginException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new SocialLoginException("PHONE_SMS_SEND_FAILED", "Aliyun phone number authentication send failed.", ex);
        }
    }

    private String resolveTemplateCode(
            PhoneSmsLoginProperties.Aliyun aliyun,
            PhoneVerificationPurpose purpose
    ) {
        Objects.requireNonNull(purpose, "purpose must not be null");
        return switch (purpose) {
            case LOGIN -> aliyun.getTemplateCode();
            case BIND_PHONE -> aliyun.getBindNewPhoneTemplateCode();
            case VERIFY_BOUND_PHONE -> aliyun.getVerifyPhoneBindingTemplateCode();
        };
    }

    private void validateAliyunProperties(PhoneSmsLoginProperties.Aliyun aliyun, String templateCode) {
        if (aliyun == null
                || !StringUtils.hasText(accessKeyProperties.getAccessKeyId())
                || !StringUtils.hasText(accessKeyProperties.getAccessKeySecret())
                || !StringUtils.hasText(aliyun.getEndpoint())
                || !StringUtils.hasText(aliyun.getSignName())
                || !StringUtils.hasText(templateCode)) {
            throw new SocialLoginException(
                    "PHONE_SMS_CONFIGURATION_INVALID",
                    "Aliyun phone number authentication access key, sign name, and template code are required."
            );
        }
    }
}
