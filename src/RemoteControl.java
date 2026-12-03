import java.io.IOException;
import java.util.List;
import java.util.Objects;

/** Invocador: executa e registra no uso normal; apenas executa na restauração. */
public final class RemoteControl {
    private final CommandHistory history;

    public RemoteControl(CommandHistory history) { this.history = Objects.requireNonNull(history); }

    public void press(Command command) throws IOException {
        command.execute();
        history.store(command);
        System.out.println("Executado: " + CommandCodec.encode(command));
    }

    /** Recebe a lista já validada por load(); não chama press() nem store(). */
    public static void replay(List<Command> commands) {
        for (Command command : commands) {
            command.execute();
            System.out.println("Reexecutado: " + CommandCodec.encode(command));
        }
    }
}
