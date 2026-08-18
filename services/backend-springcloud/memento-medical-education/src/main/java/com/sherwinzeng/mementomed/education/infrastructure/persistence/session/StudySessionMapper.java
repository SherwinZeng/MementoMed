package com.sherwinzeng.mementomed.education.infrastructure.persistence.session;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis-Plus mapper for daily study sessions.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface StudySessionMapper extends BaseMapper<StudySessionEntity> {
}
