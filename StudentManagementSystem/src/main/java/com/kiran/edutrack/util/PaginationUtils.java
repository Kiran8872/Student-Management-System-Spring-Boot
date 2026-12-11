package com.kiran.edutrack.util;

import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PaginationUtils {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
        "id",
        "registrationNumber",
        "fullName",
        "email",
        "department",
        "course",
        "yearOfStudy",
        "createdAt"
    );

    private PaginationUtils() {
    }

    public static Pageable createPageable(int page, int size, String sortBy, String sortDir) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String safeSortField = resolveSortField(sortBy);
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir)
            ? Sort.Direction.ASC
            : Sort.Direction.DESC;
        return PageRequest.of(safePage, safeSize, Sort.by(direction, safeSortField));
    }

    public static String resolveSortField(String sortBy) {
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            return "createdAt";
        }
        return sortBy;
    }

    public static String resolveSortDirection(String sortDir) {
        return "asc".equalsIgnoreCase(sortDir) ? "asc" : "desc";
    }
}
