package com.sherwinzeng.mementomed.education.infrastructure.persistence.plan;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for learner plan department rows.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface StudyPlanDepartmentMapper extends BaseMapper<StudyPlanDepartmentEntity> {
}
