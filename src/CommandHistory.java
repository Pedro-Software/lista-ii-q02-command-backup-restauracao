import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/** Persiste ações, sem serializar objetos Java nem salvar snapshots de estado. */
public final class CommandHistory implements AutoCloseable {
    private final BufferedWriter writer;

    private CommandHistory(BufferedWriter writer) { this.writer = writer; }

    public static CommandHistory create(Path file) throws IOException {
        // CREATE_NEW impede sobrescrever um histórico existente, inclusive em uma corrida.
        return new CommandHistory(Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE));
    }

    /** Registra um comando por linha e descarrega o buffer a cada ação. */
    public void store(Command command) throws IOException {
        writer.write(CommandCodec.encode(command));
        writer.newLine();
        writer.flush();
    }

    /** Reconstrói e valida TODOS os comandos, sem executar nem abrir arquivo para escrita. */
    public static List<Command> load(Path file, Devices freshDevices) throws IOException {
        List<Command> commands = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                try { commands.add(CommandCodec.decode(line, freshDevices)); }
                catch (IllegalArgumentException error) {
                    throw new IOException("Histórico inválido na linha " + lineNumber + ": " + error.getMessage(), error);
                }
            }
        } catch (NoSuchFileException error) {
            throw new IOException("Histórico não encontrado: " + file, error);
        }
        return List.copyOf(commands);
    }

    public void close() throws IOException { writer.close(); }
}
