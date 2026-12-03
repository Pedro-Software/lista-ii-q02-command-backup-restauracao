import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/** Testes sem dependências; falhas encerram a JVM com erro. */
public final class Verification {
    public static void main(String[] args) throws Exception {
        receivers();
        System.out.println("OK: todas as operações dos sete receptores e limites dos parâmetros.");
        commands();
        System.out.println("OK: comandos delegam todas as operações pelo controle remoto.");
        history();
        System.out.println("OK: histórico ordenado, receptores novos, arquivo preservado e erros sem execução parcial.");
    }

    private static void commands() throws Exception {
        Devices d = new Devices();
        Path file = Files.createTempDirectory(Path.of("out"), "commands-").resolve("history.txt");
        try (CommandHistory history = CommandHistory.create(file)) {
            RemoteControl remote = new RemoteControl(history);
            for (var op : LightCommand.Operation.values()) {
                remote.press(new LightCommand(d.light, op));
                check(d.light.state().endsWith(Boolean.toString(op == LightCommand.Operation.ON)), "comando luz");
            }
            for (var op : CeilingFanCommand.Operation.values()) {
                remote.press(new CeilingFanCommand(d.fan, op));
                check(d.fan.getSpeed().name().equals(op.name()), "comando ventilador");
            }
            for (var op : GarageDoorCommand.Operation.values()) {
                remote.press(new GarageDoorCommand(d.garage, op));
                check(d.garage.state().endsWith(op == GarageDoorCommand.Operation.STOP ? "STOPPED" : op.name()), "comando garagem");
            }
            for (var op : TVCommand.Operation.values()) {
                Integer value = switch (op) { case SET_INPUT_CHANNEL -> 3; case SET_VOLUME -> 25; default -> null; };
                remote.press(new TVCommand(d.tv, op, value));
            }
            check(d.tv.state().equals("TV: ligada=false, canal=3, volume=25"), "comandos TV");
            for (var op : SoundCommand.Operation.values()) {
                remote.press(new SoundCommand(d.sound, op, op == SoundCommand.Operation.SET_VOLUME ? 30 : null));
                if (op.name().startsWith("SET_") && op != SoundCommand.Operation.SET_VOLUME) {
                    check(d.sound.state().contains("fonte=" + op.name().substring(4)), "comando fonte do som");
                }
            }
            check(d.sound.state().equals("Sound: ligado=false, fonte=RADIO, volume=30"), "comandos som");
            for (var op : HottubCommand.Operation.values()) {
                remote.press(new HottubCommand(d.hottub, op, op == HottubCommand.Operation.SET_TEMPERATURE ? 38 : null));
                if (op == HottubCommand.Operation.JETS_ON) check(d.hottub.state().contains("jatos=true"), "comando jatos");
            }
            check(d.hottub.state().equals("Hottub: circulando=true, jatos=false, temperatura=38"), "comandos banheira");
            for (var op : SecurityControlCommand.Operation.values()) {
                remote.press(new SecurityControlCommand(d.security, op));
                check(d.security.state().endsWith(Boolean.toString(op == SecurityControlCommand.Operation.ARM)), "comando segurança");
            }
            expectInvalid(() -> new TVCommand(d.tv, TVCommand.Operation.SET_VOLUME));
            expectInvalid(() -> new TVCommand(d.tv, TVCommand.Operation.ON, 10));
            expectInvalid(() -> new TVCommand(d.tv, TVCommand.Operation.SET_VOLUME, 101));
            expectInvalid(() -> new SoundCommand(d.sound, SoundCommand.Operation.SET_VOLUME, -1));
            expectInvalid(() -> new HottubCommand(d.hottub, HottubCommand.Operation.SET_TEMPERATURE, 41));
        }
        Devices restored = new Devices();
        List<Command> loaded = CommandHistory.load(file, restored);
        check(loaded.size() == 25, "todas as 25 operações foram persistidas");
        RemoteControl.replay(loaded);
        check(d.states().equals(restored.states()), "round-trip de todas as operações");
    }

    private static void history() throws Exception {
        Path directory = Files.createTempDirectory(Path.of("out"), "history-");
        Path file = directory.resolve("history.txt");
        Devices original = new Devices();
        try (CommandHistory history = CommandHistory.create(file)) {
            RemoteControl remote = new RemoteControl(history);
            remote.press(new LightCommand(original.light, LightCommand.Operation.ON));
            remote.press(new TVCommand(original.tv, TVCommand.Operation.SET_VOLUME, 10));
            remote.press(new TVCommand(original.tv, TVCommand.Operation.SET_VOLUME, 25));
        }
        byte[] before = Files.readAllBytes(file);
        check(Files.readAllLines(file).equals(List.of("light|ON", "tv|SET_VOLUME|10", "tv|SET_VOLUME|25")), "ordem no disco");
        Devices fresh = new Devices();
        List<String> defaults = fresh.states();
        List<Command> commands = CommandHistory.load(file, fresh);
        check(fresh.states().equals(defaults), "load não executa");
        check(commands.get(0).receiver() == fresh.light && commands.get(1).receiver() == fresh.tv
                && commands.get(2).receiver() == fresh.tv, "comandos vinculados aos receptores novos");
        RemoteControl.replay(commands);
        check(fresh.states().equals(original.states()), "estado restaurado e segundo volume");
        check(Arrays.equals(before, Files.readAllBytes(file)), "histórico intacto");
        try (CommandHistory ignored = CommandHistory.create(file)) {
            throw new AssertionError("Não deve sobrescrever arquivo existente.");
        } catch (FileAlreadyExistsException expected) {
            check(Arrays.equals(before, Files.readAllBytes(file)), "arquivo existente preservado");
        }
        try {
            CommandHistory.load(directory.resolve("missing.txt"), new Devices());
            throw new AssertionError("Histórico ausente deve falhar.");
        } catch (IOException expected) {
            check(expected.getMessage().contains("não encontrado"), "mensagem arquivo ausente");
        }
        List<String> invalidRecords = List.of("", "tv", "tv|ON|1|2", "unknown|ON", "tv|UNKNOWN",
                "tv|SET_VOLUME", "tv|ON|10", "light|ON|10", "fan|GET_SPEED", "garage|ON",
                "security|ARM|1", "tv|SET_VOLUME|abc", "tv|SET_VOLUME|", "tv|SET_VOLUME|2147483648",
                "tv|SET_VOLUME|-1", "tv|SET_VOLUME|101", "tv|SET_INPUT_CHANNEL|0",
                "sound|SET_VOLUME|101", "hottub|SET_TEMPERATURE|41");
        for (String invalid : invalidRecords) {
            Path broken = directory.resolve("invalid.txt");
            Files.writeString(broken, "light|ON\n" + invalid + "\n", StandardCharsets.UTF_8);
            Devices untouched = new Devices();
            try {
                RemoteControl.replay(CommandHistory.load(broken, untouched));
                throw new AssertionError("Deveria rejeitar: " + invalid);
            } catch (IOException expected) {
                check(expected.getMessage().contains("linha 2"), "linha inválida identificada");
                check(untouched.states().equals(defaults), "sem execução parcial");
            }
        }
        Path empty = directory.resolve("empty.txt");
        Files.writeString(empty, "", StandardCharsets.UTF_8);
        check(CommandHistory.load(empty, new Devices()).isEmpty(), "histórico vazio é válido");
    }

    private static void receivers() {
        Devices d = new Devices();
        check(d.states().size() == 7, "sete receptores");
        d.light.on(); check(d.light.state().equals("Light: ligada=true"), "luz ligada");
        d.light.off(); check(d.light.state().equals("Light: ligada=false"), "luz desligada");
        d.fan.high(); check(d.fan.getSpeed() == CeilingFan.Speed.HIGH, "ventilador alto");
        d.fan.medium(); check(d.fan.getSpeed() == CeilingFan.Speed.MEDIUM, "ventilador médio");
        d.fan.low(); check(d.fan.getSpeed() == CeilingFan.Speed.LOW, "ventilador baixo");
        d.fan.off(); check(d.fan.getSpeed() == CeilingFan.Speed.OFF, "ventilador desligado");
        d.garage.up(); check(d.garage.state().endsWith("UP"), "subir garagem");
        d.garage.down(); check(d.garage.state().endsWith("DOWN"), "descer garagem");
        d.garage.stop(); check(d.garage.state().endsWith("STOPPED"), "parar garagem");
        d.tv.on(); d.tv.setInputChannel(3); d.tv.setVolume(25);
        check(d.tv.state().equals("TV: ligada=true, canal=3, volume=25"), "TV com parâmetros");
        d.tv.off(); check(d.tv.state().contains("ligada=false"), "TV desligada");
        d.sound.on(); d.sound.setCd(); d.sound.setVolume(30);
        check(d.sound.state().equals("Sound: ligado=true, fonte=CD, volume=30"), "som CD");
        d.sound.setDvd(); check(d.sound.state().contains("fonte=DVD"), "som DVD");
        d.sound.setRadio(); check(d.sound.state().contains("fonte=RADIO"), "som rádio");
        d.sound.off(); check(d.sound.state().contains("ligado=false"), "som desligado");
        d.hottub.circulate(); d.hottub.jetsOn(); d.hottub.setTemperature(38);
        check(d.hottub.state().equals("Hottub: circulando=true, jatos=true, temperatura=38"), "banheira");
        d.hottub.jetsOff(); check(d.hottub.state().contains("jatos=false"), "jatos desligados");
        d.security.arm(); check(d.security.state().endsWith("true"), "armar segurança");
        d.security.disarm(); check(d.security.state().endsWith("false"), "desarmar segurança");
        expectInvalid(() -> d.tv.setInputChannel(0));
        expectInvalid(() -> d.tv.setVolume(-1));
        expectInvalid(() -> d.tv.setVolume(101));
        expectInvalid(() -> d.sound.setVolume(-1));
        expectInvalid(() -> d.sound.setVolume(101));
        expectInvalid(() -> d.hottub.setTemperature(9));
        expectInvalid(() -> d.hottub.setTemperature(41));
    }

    private static void expectInvalid(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Era esperada uma rejeição de parâmetro inválido.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
