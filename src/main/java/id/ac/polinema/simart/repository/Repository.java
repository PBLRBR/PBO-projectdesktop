package id.ac.polinema.simart.repository;
import java.util.List;
import id.ac.polinema.simart.model.Identified;
public interface Repository<T extends Identified> {
    void save(T item);
    default String allocateId(String prefix,String fallback){return fallback;}
    default boolean persistent(){return false;}
    T findById(String id);
    List<T> findAll();
}
