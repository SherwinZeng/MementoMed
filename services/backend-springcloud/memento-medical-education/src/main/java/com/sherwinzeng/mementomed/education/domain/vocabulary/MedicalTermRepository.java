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
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface MedicalTermRepository {
    /**
     * Finds a medical term by its vocabulary identifier.
     *
     * @param termId vocabulary term identifier
     * @return matching medical term when it exists
     */
    Optional<MedicalTerm> findById(Long termId);

    default List<MedicalTerm> findByIds(List<Long> termIds) {
        return termIds.stream().map(this::findById).flatMap(Optional::stream).toList();
    }

    /**
     * Resolves one display context for every canonical term, preferring selected departments.
     *
     * @param termIds canonical vocabulary identities in required order
     * @param preferredDepartments departments selected by the learner
     * @return at most one context for each canonical term
     */
    default List<MedicalTerm> findPreferredByTermIds(
            List<Long> termIds,
            List<MedicalDepartment> preferredDepartments
    ) {
        return preferredDepartments.stream()
                .flatMap(department -> findEnabledByDepartment(department).stream())
                .filter(term -> termIds.contains(term.termId()))
                .collect(java.util.stream.Collectors.toMap(
                        MedicalTerm::termId,
                        java.util.function.Function.identity(),
                        (left, right) -> left,
                        java.util.LinkedHashMap::new
                ))
                .values()
                .stream()
                .toList();
    }

    /**
     * Lists enabled terms in a medical department for learner-facing vocabulary practice.
     *
     * @param department medical department classification
     * @return enabled vocabulary terms in the department
     */
    List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department);

    /**
     * Lists enabled terms in a medical department with offset pagination.
     *
     * <p>The default implementation keeps tests and lightweight adapters simple. Production
     * persistence adapters should override this method so large departments are not loaded in full.
     * The application layer asks for one extra row to decide whether more terms exist.</p>
     *
     * @param department medical department classification
     * @param offset zero-based offset
     * @param limit maximum number of terms to return
     * @return enabled vocabulary terms in the department page
     */
    default List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department, int offset, int limit) {
        if (offset < 0) {
            throw new IllegalArgumentException("offset must not be negative");
        }
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }
        return findEnabledByDepartment(department)
                .stream()
                .skip(offset)
                .limit(limit)
                .toList();
    }

    /**
     * Persists a medical vocabulary term.
     *
     * @param term medical term aggregate
     * @return saved medical term aggregate
     */
    MedicalTerm save(MedicalTerm term);
}
