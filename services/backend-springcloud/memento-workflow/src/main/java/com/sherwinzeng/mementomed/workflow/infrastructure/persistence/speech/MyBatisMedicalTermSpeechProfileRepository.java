package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermSpeechProfile;
import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermSpeechProfileRepository;

/**
 * MyBatis repository for durable speech-text corrections.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisMedicalTermSpeechProfileRepository implements MedicalTermSpeechProfileRepository {
    private static final int QUERY_BATCH_SIZE = 500;
    private static final String PROFILE_SOURCE = "ADMIN_WORKFLOW";

    private final MedicalTermSpeechProfileMapper mapper;
    private final Clock clock;

    @Autowired
    public MyBatisMedicalTermSpeechProfileRepository(MedicalTermSpeechProfileMapper mapper, Clock clock) {
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    public List<MedicalTermSpeechProfile> findByTermIds(Collection<Long> termIds) {
        List<Long> ids = List.copyOf(termIds);
        List<MedicalTermSpeechProfile> result = new ArrayList<>();
        for (int from = 0; from < ids.size(); from += QUERY_BATCH_SIZE) {
            List<Long> batch = ids.subList(from, Math.min(from + QUERY_BATCH_SIZE, ids.size()));
            LambdaQueryWrapper<MedicalTermSpeechProfileEntity> query = new LambdaQueryWrapper<>();
            query.in(MedicalTermSpeechProfileEntity::getTermId, batch);
            mapper.selectList(query).stream()
                    .map(entity -> new MedicalTermSpeechProfile(
                            entity.getTermId(), entity.getSpeechText(), entity.getRevision()))
                    .forEach(result::add);
        }
        return List.copyOf(result);
    }

    @Override
    public void save(MedicalTermSpeechProfile profile) {
        Instant now = clock.instant();
        MedicalTermSpeechProfileEntity entity = new MedicalTermSpeechProfileEntity();
        entity.setTermId(profile.termId());
        entity.setSpeechText(profile.speechText());
        entity.setProfileSource(PROFILE_SOURCE);
        entity.setRevision(profile.revision());
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        mapper.upsert(entity);
    }
}
