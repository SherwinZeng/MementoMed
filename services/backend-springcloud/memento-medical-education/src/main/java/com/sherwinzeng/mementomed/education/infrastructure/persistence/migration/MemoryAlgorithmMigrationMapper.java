package com.sherwinzeng.mementomed.education.infrastructure.persistence.migration;

import org.apache.ibatis.annotations.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * MyBatis mapper for memory-algorithm migration state.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Mapper
public interface MemoryAlgorithmMigrationMapper extends BaseMapper<MemoryAlgorithmMigrationEntity> {
}
