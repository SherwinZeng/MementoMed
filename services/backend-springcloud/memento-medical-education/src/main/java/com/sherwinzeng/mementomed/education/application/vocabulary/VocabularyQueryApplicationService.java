package com.sherwinzeng.mementomed.education.application.vocabulary;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalDepartment;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTerm;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermDifficulty;
import com.sherwinzeng.mementomed.education.domain.vocabulary.MedicalTermRepository;

/**
 * Application service for querying medical English vocabulary content.
 *
 * <p>This service prepares DTOs for App and H5 read flows while keeping controllers independent of
 * domain aggregate internals. It does not update learner progress; practice submission is handled
 * by the study practice application service.</p>
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
@Transactional(readOnly = true)
public class VocabularyQueryApplicationService {
    private static final int DEFAULT_PAGE_SIZE = 100;
    private static final int MAX_PAGE_SIZE = 100;

    private final MedicalTermRepository termRepository;
    private final MedicalTermAudioAssetQuery audioAssetQuery;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public VocabularyQueryApplicationService(
            MedicalTermRepository termRepository,
            MedicalTermAudioAssetQuery audioAssetQuery,
            MessageLocalizer messageLocalizer
    ) {
        this.termRepository = Objects.requireNonNull(termRepository, "termRepository must not be null");
        this.audioAssetQuery = Objects.requireNonNull(audioAssetQuery, "audioAssetQuery must not be null");
        this.messageLocalizer = Objects.requireNonNull(messageLocalizer, "messageLocalizer must not be null");
    }

    /**
     * Lists medical departments available for the first vocabulary curriculum.
     *
     * @return ordered medical department options
     */
    public List<MedicalDepartmentOption> listDepartmentOptions() {
        MedicalDepartment[] departments = MedicalDepartment.values();
        return IntStream.range(0, departments.length)
                .mapToObj(index -> MedicalDepartmentOption.from(
                        departments[index],
                        messageLocalizer,
                        index + 1
                ))
                .toList();
    }

    /**
     * Lists medical vocabulary difficulty options.
     *
     * @return ordered difficulty options
     */
    public List<MedicalTermDifficultyOption> listDifficultyOptions() {
        return Arrays.stream(MedicalTermDifficulty.values())
                .map(difficulty -> MedicalTermDifficultyOption.from(difficulty, messageLocalizer))
                .toList();
    }

    /**
     * Lists enabled medical terms in one department.
     *
     * @param departmentCode stable medical department code
     * @return enabled medical term views
     */
    public List<MedicalTermView> listEnabledTermsByDepartment(String departmentCode) {
        MedicalDepartment department = MedicalDepartment.fromCode(requireNotBlank(
                departmentCode,
                "departmentCode"
        ));
        return toViews(termRepository.findEnabledByDepartment(department));
    }

    /**
     * Lists enabled medical terms in one department using a stable page token.
     *
     * @param departmentCode stable medical department code
     * @param pageSize requested page size, capped at 100
     * @param pageToken opaque next-page token returned by the previous request
     * @return paged medical term views
     */
    public MedicalTermPage listEnabledTermsByDepartmentPage(
            String departmentCode,
            Integer pageSize,
            String pageToken
    ) {
        MedicalDepartment department = MedicalDepartment.fromCode(requireNotBlank(
                departmentCode,
                "departmentCode"
        ));
        int normalizedPageSize = normalizePageSize(pageSize);
        int offset = parsePageToken(pageToken);
        List<MedicalTermView> terms = toViews(termRepository
                .findEnabledByDepartment(department, offset, normalizedPageSize + 1));

        boolean hasMore = terms.size() > normalizedPageSize;
        List<MedicalTermView> pageItems = hasMore
                ? terms.subList(0, normalizedPageSize)
                : terms;
        String nextPageToken = hasMore ? String.valueOf(offset + normalizedPageSize) : "";
        return new MedicalTermPage(pageItems, normalizedPageSize, nextPageToken, hasMore);
    }

    /**
     * Finds a medical vocabulary term by its identifier.
     *
     * @param termId vocabulary term identifier
     * @return medical term view when the term exists
     */
    public Optional<MedicalTermView> findTermById(Long termId) {
        return termRepository.findById(requirePositive(termId, "termId"))
                .map(List::of)
                .map(this::toViews)
                .filter(views -> !views.isEmpty())
                .map(views -> views.get(0));
    }

    /**
     * Returns a medical vocabulary term by its identifier or fails when it does not exist.
     *
     * @param termId vocabulary term identifier
     * @return medical term view
     */
    public MedicalTermView getTermById(Long termId) {
        return findTermById(termId)
                .orElseThrow(() -> new IllegalArgumentException("Medical term not found: " + termId));
    }

    private List<MedicalTermView> toViews(List<MedicalTerm> terms) {
        Collection<Long> termIds = terms.stream().map(MedicalTerm::termId).distinct().toList();
        Map<Long, String> audioUrls = audioAssetQuery.findActiveAudioUrls(termIds);
        return terms.stream()
                .map(term -> MedicalTermView.from(
                        term,
                        messageLocalizer,
                        audioUrls.getOrDefault(term.termId(), "")))
                .toList();
    }

    private static Long requirePositive(Long value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
        return value;
    }

    private static String requireNotBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        String normalizedValue = value.strip();
        if (normalizedValue.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return normalizedValue;
    }

    private static int normalizePageSize(Integer pageSize) {
        if (pageSize == null) {
            return DEFAULT_PAGE_SIZE;
        }
        if (pageSize <= 0) {
            throw new IllegalArgumentException("pageSize must be positive");
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    private static int parsePageToken(String pageToken) {
        if (pageToken == null || pageToken.isBlank()) {
            return 0;
        }
        try {
            int offset = Integer.parseInt(pageToken.strip());
            if (offset < 0) {
                throw new IllegalArgumentException("pageToken must not be negative");
            }
            return offset;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("pageToken must be a valid offset", ex);
        }
    }
}
