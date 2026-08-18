package com.sherwinzeng.mementomed.education.infrastructure.persistence.plan;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for learner study plans.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface LearnerStudyPlanMapper extends BaseMapper<LearnerStudyPlanEntity> {
}
