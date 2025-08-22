package com.chrono.commons.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Search criteria DTO for filtering and searching operations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SearchCriteria {
    
    /**
     * Search term for text-based searches
     */
    private String searchTerm;
    
    /**
     * List of filters to apply
     */
    private List<FilterCriteria> filters;
    
    /**
     * List of sort criteria
     */
    private List<SortCriteria> sorts;
    
    /**
     * Page number (0-based)
     */
    private Integer page;
    
    /**
     * Page size
     */
    private Integer size;
    
    /**
     * Whether to include deleted records
     */
    private Boolean includeDeleted;
    
    /**
     * Date range for filtering
     */
    private DateRange dateRange;
    
    /**
     * Filter criteria DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FilterCriteria {
        
        private String field;
        private String operator;
        private Object value;
        private String dataType;
    }
    
    /**
     * Sort criteria DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SortCriteria {
        
        private String field;
        private String direction; // ASC, DESC
    }
    
    /**
     * Date range DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DateRange {
        
        private String startDate;
        private String endDate;
        private String dateField; // created_at, updated_at, etc.
    }
}
