package com.sherwinzeng.mementomed.education.application.vocabulary;

import java.util.List;
import java.util.Objects;

/**
 * Paged learner-facing medical term result for department vocabulary browsing.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 * @param items medical terms in the current page
 * @param pageSize requested page size after backend normalization
 * @param nextPageToken opaque token for loading the following page
 * @param hasMore whether another page can be requested
 */
public record MedicalTermPage(
        List<MedicalTermView> items,
        int pageSize,
        String nextPageToken,
        boolean hasMore
) {
    public MedicalTermPage {
        items = List.copyOf(Objects.requireNonNull(items, "items must not be null"));
        if (pageSize <= 0) {
            throw new IllegalArgumentException("pageSize must be positive");
        }
        nextPageToken = nextPageToken == null ? "" : nextPageToken;
        if (!hasMore && !nextPageToken.isBlank()) {
            throw new IllegalArgumentException("nextPageToken must be blank when hasMore is false");
        }
    }
}
