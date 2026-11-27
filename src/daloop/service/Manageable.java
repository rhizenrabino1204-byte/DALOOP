package daloop.service;

import daloop.exception.DaloopException;
import java.util.List;

/** Common operations of every service that manages records. */
public interface Manageable<T> {
    void add(T item) throws DaloopException;

    List<T> getAll();

    void update(T item) throws DaloopException;

    void delete(String id) throws DaloopException;
}
