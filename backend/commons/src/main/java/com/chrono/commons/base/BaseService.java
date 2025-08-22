package com.chrono.commons.base;

import com.chrono.commons.exceptions.ResourceNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Base service class with common functionality for all services
 */
@Slf4j
public abstract class BaseService<T extends BaseEntity, ID> {
    
    protected final BaseRepository<T, ID> repository;
    
    protected BaseService(BaseRepository<T, ID> repository) {
        this.repository = repository;
    }
    
    /**
     * Find entity by ID
     */
    public T findById(ID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), id.toString()));
    }
    
    /**
     * Find entity by ID and tenant ID
     */
    public T findByIdAndTenantId(ID id, String tenantId) {
        return repository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), id.toString(), tenantId));
    }
    
    /**
     * Find entity by ID (optional)
     */
    public Optional<T> findByIdOptional(ID id) {
        return repository.findById(id);
    }
    
    /**
     * Find entity by ID and tenant ID (optional)
     */
    public Optional<T> findByIdAndTenantIdOptional(ID id, String tenantId) {
        return repository.findByIdAndTenantId(id, tenantId);
    }
    
    /**
     * Find all entities
     */
    public List<T> findAll() {
        return repository.findAllActive();
    }
    
    /**
     * Find all entities with pagination
     */
    public Page<T> findAll(Pageable pageable) {
        return repository.findAllActive(pageable);
    }
    
    /**
     * Find all entities by tenant ID
     */
    public List<T> findAllByTenantId(String tenantId) {
        return repository.findAllByTenantId(tenantId);
    }
    
    /**
     * Find all entities by tenant ID with pagination
     */
    public Page<T> findAllByTenantId(String tenantId, Pageable pageable) {
        return repository.findAllByTenantId(tenantId, pageable);
    }
    
    /**
     * Save entity
     */
    public T save(T entity) {
        log.debug("Saving {}: {}", getEntityName(), entity);
        return repository.save(entity);
    }
    
    /**
     * Save all entities
     */
    public List<T> saveAll(List<T> entities) {
        log.debug("Saving {} entities", entities.size());
        return repository.saveAll(entities);
    }
    
    /**
     * Update entity
     */
    public T update(ID id, T entity) {
        T existingEntity = findById(id);
        updateEntityFields(existingEntity, entity);
        return repository.save(existingEntity);
    }
    
    /**
     * Update entity by ID and tenant ID
     */
    public T updateByIdAndTenantId(ID id, String tenantId, T entity) {
        T existingEntity = findByIdAndTenantId(id, tenantId);
        updateEntityFields(existingEntity, entity);
        return repository.save(existingEntity);
    }
    
    /**
     * Delete entity by ID
     */
    public void deleteById(ID id) {
        T entity = findById(id);
        entity.markAsDeleted(getCurrentUser());
        repository.save(entity);
    }
    
    /**
     * Delete entity by ID and tenant ID
     */
    public void deleteByIdAndTenantId(ID id, String tenantId) {
        T entity = findByIdAndTenantId(id, tenantId);
        entity.markAsDeleted(getCurrentUser());
        repository.save(entity);
    }
    
    /**
     * Hard delete entity by ID
     */
    public void hardDeleteById(ID id) {
        repository.deleteById(id);
    }
    
    /**
     * Hard delete entity by ID and tenant ID
     */
    public void hardDeleteByIdAndTenantId(ID id, String tenantId) {
        repository.softDeleteByIdAndTenantId(id, tenantId, 
                com.chrono.commons.utils.DateUtils.now(), getCurrentUser());
    }
    
    /**
     * Restore deleted entity
     */
    public void restore(ID id) {
        T entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), id.toString()));
        entity.restore();
        repository.save(entity);
    }
    
    /**
     * Restore deleted entity by ID and tenant ID
     */
    public void restoreByIdAndTenantId(ID id, String tenantId) {
        repository.restoreByIdAndTenantId(id, tenantId);
    }
    
    /**
     * Check if entity exists by ID
     */
    public boolean existsById(ID id) {
        return repository.existsById(id);
    }
    
    /**
     * Check if entity exists by ID and tenant ID
     */
    public boolean existsByIdAndTenantId(ID id, String tenantId) {
        return repository.existsByIdAndTenantId(id, tenantId);
    }
    
    /**
     * Count all entities
     */
    public long count() {
        return repository.countActive();
    }
    
    /**
     * Count entities by tenant ID
     */
    public long countByTenantId(String tenantId) {
        return repository.countByTenantId(tenantId);
    }
    
    /**
     * Get entity name for error messages
     */
    protected abstract String getEntityName();
    
    /**
     * Update entity fields (to be implemented by subclasses)
     */
    protected abstract void updateEntityFields(T existingEntity, T newEntity);
    
    /**
     * Get current user (to be implemented by subclasses)
     */
    protected abstract String getCurrentUser();
}
