package id.ac.polinema.simart.repository;
import java.util.*;
import id.ac.polinema.simart.model.Identified;
public final class InMemoryRepository<T extends Identified> implements Repository<T> {
    private final Map<String,T> items=new LinkedHashMap<>();
    public void save(T item) {
        items.put(item.getId(),item);
    }
    public T findById(String id) {
        return items.get(id);
    }
    public List<T> findAll() {
        return List.copyOf(items.values());
    }
}
