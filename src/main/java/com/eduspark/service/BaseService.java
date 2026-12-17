package com.eduspark.service;

import com.eduspark.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public abstract class BaseService<T, ID> {

    protected abstract JpaRepository<T, ID> repo();
    protected abstract String entityName();

    protected void validate(T entity) { }

    public List<T> findAll() { return repo().findAll(); }

    public T findById(ID id) {
        return repo().findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(entityName() + " not found (id=" + id + ")"));
    }

    @Transactional
    public T save(T entity) {
        validate(entity);
        return repo().save(entity);
    }

    @Transactional
    public void delete(ID id) {
        findById(id);
        repo().deleteById(id);
    }

    public long count() { return repo().count(); }
}
