package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.sherwinzeng.mementomed.education.application.vocabulary.MedicalTermAudioAssetQuery;

/**
 * Batched active-release audio query used by vocabulary read models.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisMedicalTermAudioAssetQuery implements MedicalTermAudioAssetQuery {
    private static final int QUERY_BATCH_SIZE = 500;

    private final MedicalTermAudioAssetQueryMapper mapper;
    private final MedicalTermAudioProperties properties;

    @Autowired
    public MyBatisMedicalTermAudioAssetQuery(
            MedicalTermAudioAssetQueryMapper mapper,
            MedicalTermAudioProperties properties
    ) {
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
    }

    @Override
    public Map<Long, String> findActiveAudioUrls(Collection<Long> termIds) {
        List<Long> ids = termIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> result = new LinkedHashMap<>();
        for (int from = 0; from < ids.size(); from += QUERY_BATCH_SIZE) {
            List<Long> batch = ids.subList(from, Math.min(from + QUERY_BATCH_SIZE, ids.size()));
            mapper.selectActiveByTermIds(properties.getReleaseChannel(), batch)
                    .forEach(row -> result.put(row.getTermId(), publicUrl(row.getObjectKey())));
        }
        return Map.copyOf(result);
    }

    private String publicUrl(String objectKey) {
        String baseUrl = Objects.requireNonNull(
                properties.getPublicAudioBaseUrl(), "publicAudioBaseUrl must not be null").strip();
        if (baseUrl.isBlank()) {
            throw new IllegalStateException("publicAudioBaseUrl must not be blank");
        }
        String normalizedBase = baseUrl.endsWith("/")
                ? baseUrl.substring(0, baseUrl.length() - 1)
                : baseUrl;
        String normalizedKey = objectKey.startsWith("/") ? objectKey.substring(1) : objectKey;
        return normalizedBase + "/" + normalizedKey;
    }
}
