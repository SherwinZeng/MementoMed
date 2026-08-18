package com.sherwinzeng.mementomed.workflow.domain.speech;

import java.util.Collection;
import java.util.List;

/**
 * Repository for canonical medical term identities used by workflow deduplication.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface CanonicalMedicalTermRepository {
    List<CanonicalMedicalTerm> findByNormalizedEnglish(Collection<String> normalizedEnglishTerms);
}
