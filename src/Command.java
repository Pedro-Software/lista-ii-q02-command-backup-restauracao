/** Ação encapsulada; os metadados permitem persistir e reconstruir o comando. */
public interface Command {
    void execute();
    Device receiver();
    Enum<?> operation();
    default Integer parameter() { return null; }
}
