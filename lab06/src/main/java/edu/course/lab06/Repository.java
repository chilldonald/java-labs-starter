package edu.course.lab06;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Repository<ID, T> {
    private final Map<ID, T> items = new LinkedHashMap<>();

    public void save(ID id, T value) {
        if (id == null || value == null) {
            throw new IllegalArgumentException("id и value не должны быть null");
        }
        items.put(id, value);
    }

    public T findById(ID id) {
        return items.get(id);
    }

    public T delete(ID id) {
        return items.remove(id);
    }

    public boolean contains(ID id) {
        return items.containsKey(id);
    }

    public List<T> findAll() {
        return new ArrayList<>(items.values());
    }

    public int size() {
        return items.size();
    }
}