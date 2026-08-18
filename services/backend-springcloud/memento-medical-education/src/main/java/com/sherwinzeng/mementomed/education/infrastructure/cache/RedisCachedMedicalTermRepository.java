package com.sherwinzeng.mementomed.education.infrastructure.cache;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.sherwinzeng.mementomed.common.logging.MementoLogContext;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermRepository;
import com.sherwinzeng.mementomed.education.infrastructure.persistence.vocabulary.MyBatisMedicalTermRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * Redis read-through cache for immutable-heavy medical vocabulary content.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Slf4j
@Primary
@Repository
public class RedisCachedMedicalTermRepository implements MedicalTermRepository {
    private static final Type TERM_LIST_TYPE = new TypeToken<List<CachedMedicalTerm>>() { }.getType();
    private static final int LOAD_LOCK_STRIPES = 64;

    private final MyBatisMedicalTermRepository delegate;
    private final StringRedisTemplate redisTemplate;
    private final MedicalEducationCacheProperties properties;
    private final Gson gson;
    private final ReentrantLock[] loadLocks = createLoadLocks();

    public RedisCachedMedicalTermRepository(
            MyBatisMedicalTermRepository delegate,
            StringRedisTemplate redisTemplate,
            MedicalEducationCacheProperties properties,
            Gson gson
    ) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
        this.redisTemplate = Objects.requireNonNull(redisTemplate, "redisTemplate must not be null");
        this.properties = Objects.requireNonNull(properties, "properties must not be null");
        this.gson = Objects.requireNonNull(gson, "gson must not be null");
    }

    @Override
    public Optional<MedicalTerm> findById(Long termId) {
        Objects.requireNonNull(termId, "termId must not be null");
        if (!properties.isEnabled()) {
            return delegate.findById(termId);
        }
        String key = termKey(termId);
        return Optional.ofNullable(readThrough(
                key,
                () -> delegate.findById(termId).orElse(null),
                this::serializeTerm,
                this::deserializeTerm
        ));
    }

    @Override
    public List<MedicalTerm> findByIds(List<Long> termIds) {
        Objects.requireNonNull(termIds, "termIds must not be null");
        if (termIds.isEmpty() || !properties.isEnabled()) {
            return delegate.findByIds(termIds);
        }
        List<Long> distinctIds = termIds.stream().filter(Objects::nonNull).distinct().toList();
        Map<Long, MedicalTerm> termsById = readTermsByIds(distinctIds);
        return termIds.stream().map(termsById::get).filter(Objects::nonNull).toList();
    }

    @Override
    public List<MedicalTerm> findPreferredByTermIds(
            List<Long> termIds,
            List<MedicalDepartment> preferredDepartments
    ) {
        List<MedicalTerm> terms = delegate.findPreferredByTermIds(termIds, preferredDepartments);
        if (properties.isEnabled()) {
            terms.forEach(term -> writeQuietly(termKey(term.contextId()), serializeTerm(term)));
        }
        return terms;
    }

    @Override
    public List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department) {
        Objects.requireNonNull(department, "department must not be null");
        if (!properties.isEnabled()) {
            return delegate.findEnabledByDepartment(department);
        }
        String key = departmentKey(department, "all");
        return readThrough(
                key,
                () -> delegate.findEnabledByDepartment(department),
                this::serializeTerms,
                this::deserializeTerms
        );
    }

    @Override
    public List<MedicalTerm> findEnabledByDepartment(MedicalDepartment department, int offset, int limit) {
        Objects.requireNonNull(department, "department must not be null");
        if (!properties.isEnabled()) {
            return delegate.findEnabledByDepartment(department, offset, limit);
        }
        String key = departmentKey(department, "page:" + offset + ":" + limit);
        return readThrough(
                key,
                () -> delegate.findEnabledByDepartment(department, offset, limit),
                this::serializeTerms,
                this::deserializeTerms
        );
    }

    @Override
    public MedicalTerm save(MedicalTerm term) {
        Optional<MedicalTerm> previous = delegate.findById(term.contextId());
        MedicalTerm saved = delegate.save(term);
        deleteQuietly(termKey(term.contextId()));
        previous.map(MedicalTerm::department).ifPresent(this::advanceDepartmentVersion);
        if (previous.map(MedicalTerm::department).filter(term.department()::equals).isEmpty()) {
            advanceDepartmentVersion(term.department());
        }
        return saved;
    }

    private Map<Long, MedicalTerm> readTermsByIds(List<Long> termIds) {
        Map<Long, MedicalTerm> termsById = new HashMap<>();
        List<Long> missingIds = new ArrayList<>();
        try {
            List<String> values = redisTemplate.opsForValue().multiGet(termIds.stream().map(this::termKey).toList());
            for (int index = 0; index < termIds.size(); index++) {
                String value = values == null ? null : values.get(index);
                if (value == null) {
                    missingIds.add(termIds.get(index));
                } else {
                    termsById.put(termIds.get(index), deserializeTerm(value));
                }
            }
        } catch (RuntimeException ex) {
            logCacheFailure("multi-get", ex);
            missingIds.addAll(termIds);
        }
        if (!missingIds.isEmpty()) {
            for (MedicalTerm term : delegate.findByIds(missingIds.stream().distinct().toList())) {
                termsById.put(term.contextId(), term);
                writeQuietly(termKey(term.contextId()), serializeTerm(term));
            }
        }
        Map<Long, MedicalTerm> ordered = new LinkedHashMap<>();
        termIds.forEach(id -> {
            if (termsById.containsKey(id)) {
                ordered.put(id, termsById.get(id));
            }
        });
        return ordered;
    }

    private <T> T readThrough(
            String key,
            Supplier<T> loader,
            java.util.function.Function<T, String> serializer,
            java.util.function.Function<String, T> deserializer
    ) {
        T cached = readQuietly(key, deserializer);
        if (cached != null) {
            return cached;
        }
        ReentrantLock lock = loadLocks[Math.floorMod(key.hashCode(), loadLocks.length)];
        lock.lock();
        try {
            cached = readQuietly(key, deserializer);
            if (cached != null) {
                return cached;
            }
            T loaded = loader.get();
            if (loaded != null) {
                writeQuietly(key, serializer.apply(loaded));
            }
            return loaded;
        } finally {
            lock.unlock();
        }
    }

    private static ReentrantLock[] createLoadLocks() {
        ReentrantLock[] locks = new ReentrantLock[LOAD_LOCK_STRIPES];
        for (int index = 0; index < locks.length; index++) {
            locks[index] = new ReentrantLock();
        }
        return locks;
    }

    private <T> T readQuietly(String key, java.util.function.Function<String, T> deserializer) {
        try {
            String value = redisTemplate.opsForValue().get(key);
            return value == null ? null : deserializer.apply(value);
        } catch (RuntimeException ex) {
            logCacheFailure("read", ex);
            return null;
        }
    }

    private void writeQuietly(String key, String value) {
        try {
            redisTemplate.opsForValue().set(key, value, properties.getMedicalTermTtl());
        } catch (RuntimeException ex) {
            logCacheFailure("write", ex);
        }
    }

    private void deleteQuietly(String key) {
        try {
            redisTemplate.delete(key);
        } catch (RuntimeException ex) {
            logCacheFailure("delete", ex);
        }
    }

    private void advanceDepartmentVersion(MedicalDepartment department) {
        try {
            redisTemplate.opsForValue().increment(departmentVersionKey(department));
        } catch (RuntimeException ex) {
            logCacheFailure("version-increment", ex);
        }
    }

    private String termKey(Long termId) {
        return prefix() + "term:" + termId;
    }

    private String departmentKey(MedicalDepartment department, String suffix) {
        return prefix() + "department:" + department.code() + ":v" + departmentVersion(department) + ":" + suffix;
    }

    private String departmentVersionKey(MedicalDepartment department) {
        return prefix() + "department:" + department.code() + ":version";
    }

    private long departmentVersion(MedicalDepartment department) {
        try {
            String value = redisTemplate.opsForValue().get(departmentVersionKey(department));
            return value == null ? 1L : Long.parseLong(value);
        } catch (RuntimeException ex) {
            logCacheFailure("version-read", ex);
            return 1L;
        }
    }

    private String prefix() {
        String prefix = properties.getKeyPrefix();
        String normalizedPrefix = prefix.endsWith(":") ? prefix : prefix + ":";
        return normalizedPrefix + "catalog-v4:";
    }

    private String serializeTerm(MedicalTerm term) {
        return gson.toJson(CachedMedicalTerm.from(term));
    }

    private MedicalTerm deserializeTerm(String json) {
        return gson.fromJson(json, CachedMedicalTerm.class).toDomain();
    }

    private String serializeTerms(List<MedicalTerm> terms) {
        return gson.toJson(terms.stream().map(CachedMedicalTerm::from).toList());
    }

    private List<MedicalTerm> deserializeTerms(String json) {
        List<CachedMedicalTerm> terms = gson.fromJson(json, TERM_LIST_TYPE);
        return terms.stream().map(CachedMedicalTerm::toDomain).toList();
    }

    private void logCacheFailure(String operation, RuntimeException ex) {
        log.warn("{} medical-term cache {} failed; falling back to MySQL: {}",
                MementoLogContext.LOG_TITLE, operation, ex.getMessage());
    }
}
