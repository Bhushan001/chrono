package com.chrono.commons.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pagination information DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaginationInfo {
    
    /**
     * Current page number (0-based)
     */
    @JsonProperty("page")
    private int page;
    
    /**
     * Page size
     */
    @JsonProperty("size")
    private int size;
    
    /**
     * Total number of elements
     */
    @JsonProperty("totalElements")
    private long totalElements;
    
    /**
     * Total number of pages
     */
    @JsonProperty("totalPages")
    private int totalPages;
    
    /**
     * Number of elements in current page
     */
    @JsonProperty("numberOfElements")
    private int numberOfElements;
    
    /**
     * Whether this is the first page
     */
    @JsonProperty("first")
    private boolean first;
    
    /**
     * Whether this is the last page
     */
    @JsonProperty("last")
    private boolean last;
    
    /**
     * Whether there is a next page
     */
    @JsonProperty("hasNext")
    private boolean hasNext;
    
    /**
     * Whether there is a previous page
     */
    @JsonProperty("hasPrevious")
    private boolean hasPrevious;
    
    /**
     * Sort information
     */
    @JsonProperty("sort")
    private SortInfo sort;
    
    /**
     * Create pagination info from Spring Page
     */
    public static PaginationInfo from(org.springframework.data.domain.Page<?> page) {
        return PaginationInfo.builder()
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .numberOfElements(page.getNumberOfElements())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .sort(SortInfo.from(page.getSort()))
                .build();
    }
    
    /**
     * Create pagination info with basic parameters
     */
    public static PaginationInfo of(int page, int size, long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / size);
        return PaginationInfo.builder()
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .first(page == 0)
                .last(page >= totalPages - 1)
                .hasNext(page < totalPages - 1)
                .hasPrevious(page > 0)
                .build();
    }
    
    /**
     * Sort information DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class SortInfo {
        
        @JsonProperty("sorted")
        private boolean sorted;
        
        @JsonProperty("unsorted")
        private boolean unsorted;
        
        @JsonProperty("empty")
        private boolean empty;
        
        @JsonProperty("orders")
        private java.util.List<OrderInfo> orders;
        
        public static SortInfo from(org.springframework.data.domain.Sort sort) {
            if (sort == null) {
                return SortInfo.builder()
                        .sorted(false)
                        .unsorted(true)
                        .empty(true)
                        .build();
            }
            
            java.util.List<OrderInfo> orders = sort.get().map(order -> 
                OrderInfo.builder()
                        .property(order.getProperty())
                        .direction(order.getDirection().name())
                        .ignoreCase(order.isIgnoreCase())
                        .nullHandling(order.getNullHandling().name())
                        .build()
            ).toList();
            
            return SortInfo.builder()
                    .sorted(sort.isSorted())
                    .unsorted(sort.isUnsorted())
                    .empty(sort.isEmpty())
                    .orders(orders)
                    .build();
        }
    }
    
    /**
     * Order information DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class OrderInfo {
        
        @JsonProperty("property")
        private String property;
        
        @JsonProperty("direction")
        private String direction;
        
        @JsonProperty("ignoreCase")
        private boolean ignoreCase;
        
        @JsonProperty("nullHandling")
        private String nullHandling;
    }
}
