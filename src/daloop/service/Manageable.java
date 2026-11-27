package daloop.service;

import daloop.exception.DaloopException;
import java.util.List;

public interface Manageable<T> {
    void add(T item) throws DaloopException;

    List<T> getAll();

    void update(T item) throws DaloopException;

    void delete(String id) throws DaloopException;
}
