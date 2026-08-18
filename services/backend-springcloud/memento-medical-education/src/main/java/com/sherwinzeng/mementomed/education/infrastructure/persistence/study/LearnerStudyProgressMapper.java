package com.sherwinzeng.mementomed.education.infrastructure.persistence.study;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for learner progress records in the medical education service.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface LearnerStudyProgressMapper extends BaseMapper<LearnerStudyProgressEntity> {
}
