package com.pos.dao;
import java.util.List;
import com.pos.exceptions.DatabaseException;

public interface BaseDAO<T> {
    void insert(T t) throws DatabaseException;
    void update(T t) throws DatabaseException;
    void delete(int id) throws DatabaseException;
    T getById(int id) throws DatabaseException;
    List<T> getAll() throws DatabaseException;
}
