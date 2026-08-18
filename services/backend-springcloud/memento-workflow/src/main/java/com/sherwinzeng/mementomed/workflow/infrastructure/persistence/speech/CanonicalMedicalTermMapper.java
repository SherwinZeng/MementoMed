package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for canonical medical term workflow projections.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface CanonicalMedicalTermMapper extends BaseMapper<CanonicalMedicalTermEntity> {
}
