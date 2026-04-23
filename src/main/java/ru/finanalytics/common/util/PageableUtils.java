package ru.finanalytics.common.util;

import org.springframework.data.domain.*;

import java.util.List;
import java.util.Set;

public final class PageableUtils {

    private PageableUtils() {
    }

    public static Pageable sanitize(
            Pageable pageable,
            Set<String> allowedSortFields,
            Sort defaultSort
    ) {
        List<Sort.Order> validOrders = pageable.getSort().stream()
                .filter(order -> allowedSortFields.contains(order.getProperty()))
                .toList();

        Sort sort = validOrders.isEmpty() ? defaultSort : Sort.by(validOrders);

        int page = Math.max(pageable.getPageNumber(), 0);
        int size = Math.min(Math.max(pageable.getPageSize(), 1), 100);

        return PageRequest.of(page, size, sort);
    }
}