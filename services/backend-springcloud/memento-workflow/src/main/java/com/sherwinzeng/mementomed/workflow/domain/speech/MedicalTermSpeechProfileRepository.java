package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.util.Collection;
import java.util.List;

/**
 * Repository for persisted medical term speech-text corrections.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MedicalTermSpeechProfileRepository {
    List<MedicalTermSpeechProfile> findByTermIds(Collection<Long> termIds);

    void save(MedicalTermSpeechProfile profile);
}
