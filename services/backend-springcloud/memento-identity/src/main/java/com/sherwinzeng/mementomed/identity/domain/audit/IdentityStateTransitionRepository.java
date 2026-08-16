package com.sherwinzeng.mementomed.identity.domain.audit;

/**
 * Repository contract for identity state transition audit records.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
public interface IdentityStateTransitionRepository {
    /**
     * Appends one immutable state transition record.
     *
     * @param transition transition audit record
     */
    void append(IdentityStateTransition transition);
}
