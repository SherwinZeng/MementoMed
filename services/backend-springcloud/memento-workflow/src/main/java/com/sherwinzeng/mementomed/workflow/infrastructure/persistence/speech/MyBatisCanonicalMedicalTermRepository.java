package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sherwinzeng.mementomed.workflow.domain.speech.CanonicalMedicalTerm;
import com.sherwinzeng.mementomed.workflow.domain.speech.CanonicalMedicalTermRepository;

/**
 * MyBatis repository for globally deduplicated canonical medical terms.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Repository
public class MyBatisCanonicalMedicalTermRepository implements CanonicalMedicalTermRepository {
    private static final int QUERY_BATCH_SIZE = 500;

    private final CanonicalMedicalTermMapper mapper;

    @Autowired
    public MyBatisCanonicalMedicalTermRepository(CanonicalMedicalTermMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public List<CanonicalMedicalTerm> findByNormalizedEnglish(Collection<String> normalizedEnglishTerms) {
        List<String> terms = List.copyOf(normalizedEnglishTerms);
        List<CanonicalMedicalTerm> result = new ArrayList<>();
        for (int from = 0; from < terms.size(); from += QUERY_BATCH_SIZE) {
            List<String> batch = terms.subList(from, Math.min(from + QUERY_BATCH_SIZE, terms.size()));
            LambdaQueryWrapper<CanonicalMedicalTermEntity> query = new LambdaQueryWrapper<>();
            query.in(CanonicalMedicalTermEntity::getNormalizedEnglish, batch)
                    .eq(CanonicalMedicalTermEntity::getDeleted, 0);
            mapper.selectList(query).stream()
                    .map(entity -> new CanonicalMedicalTerm(
                            entity.getId(),
                            entity.getEnglishTerm(),
                            entity.getNormalizedEnglish(),
                            Boolean.TRUE.equals(entity.getEnabled())))
                    .forEach(result::add);
        }
        return List.copyOf(result);
    }
}
