package com.sherwinzeng.mementomed.education.application.vocabulary;

import java.util.Collection;
import java.util.Map;

/**
 * Application query port exposing only active canonical-term audio URLs.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MedicalTermAudioAssetQuery {
    Map<Long, String> findActiveAudioUrls(Collection<Long> termIds);
}
