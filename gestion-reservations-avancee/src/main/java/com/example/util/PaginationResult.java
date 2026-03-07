package com.example.util;

import java.util.List;

public class PaginationResult<T> {

    private List<T> items;
    private int currentPage;
    private int pageSize;
    private long totalItems;
    private int totalPages;

    public PaginationResult(List<T> items, int currentPage, int pageSize, long totalItems) {
        this.items = items;
        this.currentPage = currentPage;
        this.pageSize = pageSize;
        this.totalItems = totalItems;
        this.totalPages = (int) Math.ceil((double) totalItems / pageSize);
    }

    public List<T> getItems() {
        return items;
    }

    public int getCurrentPage() {
        return currentPage;
    }

    public int getPageSize() {
        return pageSize;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean hasNext() {
        return currentPage < totalPages;
    }

    public boolean hasPrevious() {
        return currentPage > 1;
    }

    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }

    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public int getFirstResult() {
        return (currentPage - 1) * pageSize + 1;
    }

    public int getLastResult() {
        int last = currentPage * pageSize;
        return last > totalItems ? (int) totalItems : last;
    }

    @Override
    public String toString() {
        return String.format("Page %d/%d (%d éléments)", currentPage, totalPages, totalItems);
    }
}