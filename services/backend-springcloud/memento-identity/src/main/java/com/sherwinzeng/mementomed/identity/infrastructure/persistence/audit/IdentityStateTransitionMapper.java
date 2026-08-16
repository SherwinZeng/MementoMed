package com.sherwinzeng.mementomed.identity.infrastructure.persistence.audit;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for identity state transition audit records.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface IdentityStateTransitionMapper extends BaseMapper<IdentityStateTransitionEntity> {
}
