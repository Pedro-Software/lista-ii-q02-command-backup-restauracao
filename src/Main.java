import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Path;
import java.util.List;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        try {
            if (args.length != 2 || !(args[0].equals("gravar") || args[0].equals("restaurar"))) {
                throw new IllegalArgumentException("Uso: java -cp out Main <gravar|restaurar> <arquivo>");
            }
            Path file = Path.of(args[1]);
            Devices devices = new Devices();
            if (args[0].equals("gravar")) {
                try (CommandHistory history = CommandHistory.create(file)) {
                    RemoteControl remote = new RemoteControl(history);
                    for (Command command : demo(devices)) remote.press(command);
                }
                printState("Estado final (gravar)", devices);
            } else {
                printState("Estado inicial (novos receptores)", devices);
                List<Command> commands = CommandHistory.load(file, devices);
                RemoteControl.replay(commands);
                printState("Estado restaurado", devices);
            }
        } catch (FileAlreadyExistsException error) {
            System.err.println("Erro: arquivo já existe: " + error.getFile() + ". Escolha outro caminho.");
            System.exit(1);
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("Erro: " + error.getMessage());
            System.exit(1);
        }
    }

    /** Todas as alterações da demonstração passam por objetos Command. */
    private static List<Command> demo(Devices d) {
        return List.of(
                new LightCommand(d.light, LightCommand.Operation.ON),
                new CeilingFanCommand(d.fan, CeilingFanCommand.Operation.HIGH),
                new GarageDoorCommand(d.garage, GarageDoorCommand.Operation.UP),
                new GarageDoorCommand(d.garage, GarageDoorCommand.Operation.STOP),
                new TVCommand(d.tv, TVCommand.Operation.ON),
                new TVCommand(d.tv, TVCommand.Operation.SET_INPUT_CHANNEL, 3),
                new TVCommand(d.tv, TVCommand.Operation.SET_VOLUME, 10),
                new SoundCommand(d.sound, SoundCommand.Operation.ON),
                new SoundCommand(d.sound, SoundCommand.Operation.SET_CD),
                new SoundCommand(d.sound, SoundCommand.Operation.SET_VOLUME, 30),
                new HottubCommand(d.hottub, HottubCommand.Operation.CIRCULATE),
                new HottubCommand(d.hottub, HottubCommand.Operation.JETS_ON),
                new HottubCommand(d.hottub, HottubCommand.Operation.SET_TEMPERATURE, 38),
                new SecurityControlCommand(d.security, SecurityControlCommand.Operation.ARM),
                new TVCommand(d.tv, TVCommand.Operation.SET_VOLUME, 25));
    }

    private static void printState(String title, Devices devices) {
        System.out.println("=== " + title + " ===");
        devices.states().forEach(System.out::println);
    }
}
