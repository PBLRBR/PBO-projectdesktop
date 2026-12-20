package id.ac.polinema.simart.repository.jdbc;

import id.ac.polinema.simart.config.DatabaseConnection;
import id.ac.polinema.simart.model.Identified;
import id.ac.polinema.simart.repository.Repository;
import java.sql.*;
import java.util.*;

/** Maps relational rows to domain objects, and uses prepared statements for values. */
public final class JdbcRepository<T extends Identified> implements Repository<T> {
    @FunctionalInterface public interface Mapper<T> { T map(Connection c, ResultSet r) throws SQLException; }
    @FunctionalInterface public interface Writer<T> { void write(Connection c, T value) throws SQLException; }
    private final DatabaseConnection db;
    private final String select, idColumn;
    private final Mapper<T> mapper;
    private final Writer<T> writer;
    public JdbcRepository(DatabaseConnection db,String select,String idColumn,Mapper<T> mapper,Writer<T> writer) {
        this.db=db; this.select=select; this.idColumn=idColumn; this.mapper=mapper; this.writer=writer;
    }
    public List<T> findAll() { return query(null); }
    public T findById(String id) {
        if (id == null) {
            return null;
        }
        List<T> hasil = query(id);
        if (hasil.isEmpty()) {
            return null;
        }
        return hasil.get(0);
    }
    private List<T> query(String id) {
        return db.read(c -> {
            // select and idColumn are developer-defined constants, never user input.
            String sql="SELECT * FROM ("+select+") AS records"+(id==null?"":" WHERE "+idColumn+" = CAST(? AS integer)")+" ORDER BY "+idColumn;
            try (PreparedStatement p=c.prepareStatement(sql)) {
                if(id!=null)p.setString(1,id);
                try(ResultSet r=p.executeQuery()) {
                    List<T> values=new ArrayList<>();
                    while(r.next())values.add(mapper.map(c,r));
                    return List.copyOf(values);
                }
            }
        });
    }
    public void save(T item) { db.execute(()->db.read(c->{writer.write(c,item);return null;})); }
    @Override public String allocateId(String prefix,String fallback) { return db.nextId(prefix); }
    @Override public boolean persistent() { return true; }
}
