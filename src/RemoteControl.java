/** Invocador: recebe um Command sem precisar conhecer os métodos do receptor. */
public final class RemoteControl {
    public void press(Command command) {
        command.execute();
    }
}
