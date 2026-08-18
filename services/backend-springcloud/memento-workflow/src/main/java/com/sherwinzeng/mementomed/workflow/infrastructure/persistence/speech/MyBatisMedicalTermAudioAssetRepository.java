package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAsset;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAssetRepository;

/**
 * MyBatis repository for immutable canonical-term audio assets.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisMedicalTermAudioAssetRepository implements MedicalTermAudioAssetRepository {
    private static final int QUERY_BATCH_SIZE = 500;
    private static final int INSERT_BATCH_SIZE = 200;

    private final MedicalTermAudioAssetMapper mapper;

    @Autowired
    public MyBatisMedicalTermAudioAssetRepository(MedicalTermAudioAssetMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public List<MedicalTermAudioAsset> findReusableByTermIds(Collection<Long> termIds) {
        List<Long> ids = List.copyOf(termIds);
        List<MedicalTermAudioAsset> result = new ArrayList<>();
        for (int from = 0; from < ids.size(); from += QUERY_BATCH_SIZE) {
            List<Long> batch = ids.subList(from, Math.min(from + QUERY_BATCH_SIZE, ids.size()));
            LambdaQueryWrapper<MedicalTermAudioAssetEntity> query = new LambdaQueryWrapper<>();
            query.in(MedicalTermAudioAssetEntity::getTermId, batch)
                    .eq(MedicalTermAudioAssetEntity::getAssetStatus, "READY")
                    .orderByDesc(MedicalTermAudioAssetEntity::getCreatedAt);
            mapper.selectList(query).stream()
                    .map(SpeechPersistenceConverter::toDomain)
                    .forEach(result::add);
        }
        return List.copyOf(result);
    }

    @Override
    public void insertAll(Collection<MedicalTermAudioAsset> assets) {
        List<MedicalTermAudioAssetEntity> entities = assets.stream()
                .map(SpeechPersistenceConverter::toEntity)
                .toList();
        for (int from = 0; from < entities.size(); from += INSERT_BATCH_SIZE) {
            List<MedicalTermAudioAssetEntity> batch = entities.subList(
                    from, Math.min(from + INSERT_BATCH_SIZE, entities.size()));
            if (mapper.insertBatch(batch) != batch.size()) {
                throw new IllegalStateException("Failed to insert all medical term audio assets");
            }
        }
    }

    @Override
    public int countByReleaseId(String releaseId) {
        LambdaQueryWrapper<MedicalTermAudioAssetEntity> query = new LambdaQueryWrapper<>();
        query.eq(MedicalTermAudioAssetEntity::getReleaseId, releaseId)
                .eq(MedicalTermAudioAssetEntity::getAssetStatus, "READY");
        return Math.toIntExact(mapper.selectCount(query));
    }
}
