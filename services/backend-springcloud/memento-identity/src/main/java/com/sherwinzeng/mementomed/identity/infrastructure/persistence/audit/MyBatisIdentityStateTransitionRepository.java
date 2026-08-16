package com.sherwinzeng.mementomed.identity.infrastructure.persistence.audit;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.sherwinzeng.mementomed.identity.domain.audit.IdentityStateTransition;
import com.sherwinzeng.mementomed.identity.domain.audit.IdentityStateTransitionRepository;

/**
 * MyBatis-Plus repository for immutable identity state transition audit records.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisIdentityStateTransitionRepository implements IdentityStateTransitionRepository {
    private final IdentityStateTransitionMapper transitionMapper;

    @Autowired
    public MyBatisIdentityStateTransitionRepository(IdentityStateTransitionMapper transitionMapper) {
        this.transitionMapper = Objects.requireNonNull(transitionMapper, "transitionMapper must not be null");
    }

    @Override
    public void append(IdentityStateTransition transition) {
        Objects.requireNonNull(transition, "transition must not be null");
        IdentityStateTransitionEntity entity = new IdentityStateTransitionEntity();
        entity.setId(transition.id());
        entity.setAggregateType(transition.aggregateType());
        entity.setAggregateId(transition.aggregateId());
        entity.setFromState(transition.fromState());
        entity.setToState(transition.toState());
        entity.setTransitionEvent(transition.transitionEvent());
        entity.setDomainEventId(transition.domainEventId());
        entity.setReason(transition.reason());
        entity.setOccurredAt(transition.occurredAt());
        transitionMapper.insert(entity);
    }
}
