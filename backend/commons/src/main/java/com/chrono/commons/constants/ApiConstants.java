package com.chrono.commons.constants;

/**
 * API Constants for the Chrono application
 */
public final class ApiConstants {
    
    private ApiConstants() {
        // Private constructor to prevent instantiation
    }
    
    // API Version
    public static final String API_VERSION = "v1";
    public static final String API_BASE_PATH = "/api/" + API_VERSION;
    
    // Common API Endpoints
    public static final String HEALTH_ENDPOINT = "/health";
    public static final String ACTUATOR_ENDPOINT = "/actuator";
    public static final String SWAGGER_ENDPOINT = "/swagger-ui.html";
    
    // Auth Service Endpoints
    public static final String AUTH_BASE_PATH = API_BASE_PATH + "/auth";
    public static final String LOGIN_ENDPOINT = "/login";
    public static final String REGISTER_ENDPOINT = "/register";
    public static final String REFRESH_TOKEN_ENDPOINT = "/refresh";
    public static final String LOGOUT_ENDPOINT = "/logout";
    public static final String VALIDATE_TOKEN_ENDPOINT = "/validate";
    
    // User Service Endpoints
    public static final String USER_BASE_PATH = API_BASE_PATH + "/users";
    public static final String USER_PROFILE_ENDPOINT = "/profile";
    public static final String USER_PREFERENCES_ENDPOINT = "/preferences";
    
    // Mapper Service Endpoints
    public static final String MAPPER_BASE_PATH = API_BASE_PATH + "/mapper";
    public static final String MAPPING_CONFIG_ENDPOINT = "/config";
    public static final String MAPPING_VALIDATE_ENDPOINT = "/validate";
    
    // Engine Service Endpoints
    public static final String ENGINE_BASE_PATH = API_BASE_PATH + "/engine";
    public static final String PROCESS_ENDPOINT = "/process";
    public static final String STATUS_ENDPOINT = "/status";
    
    // Orchestrator Service Endpoints
    public static final String ORCHESTRATOR_BASE_PATH = API_BASE_PATH + "/orchestrator";
    public static final String WORKFLOW_ENDPOINT = "/workflow";
    public static final String SCHEDULE_ENDPOINT = "/schedule";
    
    // ETL Service Endpoints
    public static final String ETL_BASE_PATH = API_BASE_PATH + "/etl";
    public static final String EXTRACT_ENDPOINT = "/extract";
    public static final String TRANSFORM_ENDPOINT = "/transform";
    public static final String LOAD_ENDPOINT = "/load";
    
    // HTTP Headers
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String CONTENT_TYPE_HEADER = "Content-Type";
    public static final String ACCEPT_HEADER = "Accept";
    public static final String TENANT_ID_HEADER = "X-Tenant-ID";
    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    
    // Content Types
    public static final String APPLICATION_JSON = "application/json";
    public static final String APPLICATION_XML = "application/xml";
    public static final String TEXT_PLAIN = "text/plain";
    
    // Pagination
    public static final String PAGE_PARAM = "page";
    public static final String SIZE_PARAM = "size";
    public static final String SORT_PARAM = "sort";
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_PAGE_SIZE = 100;
    
    // Date Formats
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    public static final String TIMEZONE_UTC = "UTC";
    
    // File Upload
    public static final String FILE_UPLOAD_ENDPOINT = "/upload";
    public static final String FILE_DOWNLOAD_ENDPOINT = "/download";
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    public static final String[] ALLOWED_FILE_TYPES = {".csv", ".xlsx", ".xls", ".json", ".xml"};
    
    // Rate Limiting
    public static final int DEFAULT_RATE_LIMIT = 100; // requests per minute
    public static final int AUTH_RATE_LIMIT = 10; // login attempts per minute
    
    // Cache
    public static final String USER_CACHE = "userCache";
    public static final String TOKEN_CACHE = "tokenCache";
    public static final int CACHE_TTL = 3600; // 1 hour in seconds
}
