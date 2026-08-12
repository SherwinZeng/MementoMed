package com.sherwinzeng.mementomed.education.domain.vocabulary;

import java.util.List;
import java.util.Optional;

/**
 * Repository contract for medical English vocabulary terms.
 *
 * <p>The domain depends on this abstraction so vocabulary content can later be stored in MySQL,
 * seeded from curated medical word lists, or synchronized from an authoring tool without changing
 * the learning model.</p>
 *
 * @author sherwinzeng <zengxiangruiit@gmail.com>
 */
public interface MedicalTermRepository {
    /**
     * Finds a medical term by its vocabulary identifier.
     *
     * @param termId vocabulary term identifier
     * @return matching medical term when it exists
     */
    Optional<MedicalTerm> findById(Long termId);

    /**
     * Lists enabled terms in a medical department for learner-facing vocabulary practice.
     *
     * @param department medical department classification
     * @return enabled vocabulary terms in the department
     */
    List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department);

    /**
     * Persists a medical vocabulary term.
     *
     * @param term medical term aggregate
     * @return saved medical term aggregate
     */
    MedicalTerm save(MedicalTerm term);
}
