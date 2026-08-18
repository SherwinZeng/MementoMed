package com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for medical English vocabulary terms.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface MedicalTermMapper extends BaseMapper<MedicalTermEntity> {
}
