package id.ac.polinema.simart.repository;

/** A single business operation, committed or rolled back together in JDBC mode. */
public interface UnitOfWork {
    @FunctionalInterface
    interface Work<T, E extends Exception> { T run() throws E; }
    <T, E extends Exception> T execute(Work<T, E> work) throws E;

    UnitOfWork MEMORY = new UnitOfWork() {
        public <T, E extends Exception> T execute(Work<T, E> work) throws E {
            return work.run();
        }
    };
}
