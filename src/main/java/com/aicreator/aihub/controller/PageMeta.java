package com.aicreator.aihub.controller;

import org.springframework.data.domain.Page;

/**
 * Shared immutable pagination metadata calculated from a Spring Data {@link Page}.
 */
public record PageMeta(
        long totalItems,
        int currentPage,
        int totalPages,
        long startItem,
        long endItem) {

    public static PageMeta from(Page<?> page) {
        if (page == null) {
            return new PageMeta(0L, 1, 0, 0L, 0L);
        }
        long totalItems = page.getTotalElements();
        int totalPages = totalItems == 0 ? 0 : page.getTotalPages();
        int currentPage = totalPages == 0 ? 1 : page.getNumber() + 1;
        long startItem = totalItems == 0 ? 0 : (long) page.getNumber() * page.getSize() + 1;
        long endItem = totalItems == 0 ? 0 : startItem + page.getNumberOfElements() - 1;
        return new PageMeta(totalItems, currentPage, totalPages, startItem, endItem);
    }
}
