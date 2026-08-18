package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.util.Collection;
import java.util.List;

/**
 * Repository for ready immutable speech assets and release verification counts.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MedicalTermAudioAssetRepository {
    List<MedicalTermAudioAsset> findReusableByTermIds(Collection<Long> termIds);

    void insertAll(Collection<MedicalTermAudioAsset> assets);

    int countByReleaseId(String releaseId);
}
