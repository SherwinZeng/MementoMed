package com.sherwinzeng.mementomed.identity.infrastructure.persistence.profile;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for medical learner profiles.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface MedicalLearnerProfileMapper extends BaseMapper<MedicalLearnerProfileEntity> {
}
