import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Integração real: cada chamada do Main inicia uma JVM independente. */
public final class ConsoleVerification {
    private record Result(int exitCode, String output) { }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory(Path.of("out"), "console-");
        Path file = directory.resolve("demo.txt");
        Result recorded = run(directory.resolve("gravar.log"), "gravar", file.toString());
        check(recorded.exitCode() == 0, "gravar deve terminar com sucesso");
        byte[] before = Files.readAllBytes(file);
        List<String> records = Files.readAllLines(file, StandardCharsets.UTF_8);
        check(records.equals(List.of("light|ON", "fan|HIGH", "garage|UP", "garage|STOP",
                "tv|ON", "tv|SET_INPUT_CHANNEL|3", "tv|SET_VOLUME|10", "sound|ON", "sound|SET_CD",
                "sound|SET_VOLUME|30", "hottub|CIRCULATE", "hottub|JETS_ON",
                "hottub|SET_TEMPERATURE|38", "security|ARM", "tv|SET_VOLUME|25")), "ordem das 15 ações");

        Result restored = run(directory.resolve("restaurar.log"), "restaurar", file.toString());
        check(restored.exitCode() == 0, "restaurar deve terminar com sucesso");
        List<String> recordedStates = finalStates(recorded.output());
        check(recordedStates.equals(List.of("Light: ligada=true", "CeilingFan: velocidade=HIGH",
                "GarageDoor: movimento=STOPPED", "TV: ligada=true, canal=3, volume=25",
                "Sound: ligado=true, fonte=CD, volume=30", "Hottub: circulando=true, jatos=true, temperatura=38",
                "SecurityControl: armado=true")), "estado final dos sete receptores");
        check(recordedStates.equals(finalStates(restored.output())), "estados finais idênticos entre JVMs");
        String initialBlock = "=== Estado inicial (novos receptores) ===\n"
                + String.join("\n", new Devices().states()) + "\n";
        check(restored.output().replace("\r\n", "\n").startsWith(initialBlock), "estado inicial padrão");
        List<String> replayed = restored.output().lines().filter(line -> line.startsWith("Reexecutado: "))
                .map(line -> line.substring("Reexecutado: ".length())).toList();
        check(replayed.equals(records), "reexecução na mesma ordem");
        check(Arrays.equals(before, Files.readAllBytes(file)), "bytes preservados pela restauração");

        Result repeated = run(directory.resolve("existente.log"), "gravar", file.toString());
        check(repeated.exitCode() == 1 && repeated.output().contains("Escolha outro caminho"), "destino existente");
        check(Arrays.equals(before, Files.readAllBytes(file)), "destino existente não sobrescrito");
        Result missing = run(directory.resolve("ausente.log"), "restaurar", directory.resolve("ausente.txt").toString());
        check(missing.exitCode() == 1 && missing.output().contains("Histórico não encontrado"), "arquivo ausente");

        Path invalid = directory.resolve("invalido.txt");
        Files.writeString(invalid, "light|ON\ntv|SET_VOLUME|abc\n", StandardCharsets.UTF_8);
        Result broken = run(directory.resolve("invalido.log"), "restaurar", invalid.toString());
        check(broken.exitCode() == 1 && broken.output().contains("linha 2"), "linha inválida com erro");
        check(!broken.output().contains("Reexecutado:") && !broken.output().contains("=== Estado restaurado"),
                "nenhuma reexecução antes de validar o arquivo inteiro");
        Result usage = run(directory.resolve("uso.log"));
        check(usage.exitCode() == 1 && usage.output().contains("Uso:"), "argumentos ausentes");
        Result unknown = run(directory.resolve("modo.log"), "outro", file.toString());
        check(unknown.exitCode() == 1 && unknown.output().contains("Uso:"), "modo desconhecido");

        System.out.println("OK: gravar/restaurar em JVMs separadas; sete estados iguais; TV com volume 25.");
        System.out.println("OK: ordem das 15 ações e bytes do histórico preservados.");
        System.out.println("OK: destino existente, histórico ausente, linha inválida e uso incorreto retornam erro 1.");
        System.out.println("Evidências: " + directory);
        System.out.println("Trecho observado (estado restaurado):");
        recordedStates.forEach(System.out::println);
    }

    private static Result run(Path log, String... arguments) throws Exception {
        var command = new java.util.ArrayList<String>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.add("-Dfile.encoding=UTF-8");
        command.add("-cp");
        command.add(Path.of("out").toAbsolutePath().toString());
        command.add("Main");
        command.addAll(List.of(arguments));
        Process process = new ProcessBuilder(command).redirectErrorStream(true).redirectOutput(log.toFile()).start();
        if (!process.waitFor(10, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new AssertionError("Tempo limite excedido: " + command);
        }
        return new Result(process.exitValue(), Files.readString(log, StandardCharsets.UTF_8));
    }

    private static List<String> finalStates(String output) {
        List<String> lines = output.lines().toList();
        check(lines.size() >= 8, "saída deve conter cabeçalho e sete estados");
        return lines.subList(lines.size() - 7, lines.size());
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
