/** Formato UTF-8: receptor|OPERACAO ou receptor|OPERACAO|inteiro. */
public final class CommandCodec {
    private CommandCodec() { }

    public static String encode(Command command) {
        return command.receiver().id() + "|" + command.operation().name()
                + (command.parameter() == null ? "" : "|" + command.parameter());
    }

    public static Command decode(String line, Devices devices) {
        String[] fields = line.split("\\|", -1);
        if (fields.length < 2 || fields.length > 3) {
            throw new IllegalArgumentException("Esperado receptor|OPERACAO[|inteiro].");
        }
        Integer parameter = null;
        if (fields.length == 3) {
            try { parameter = Integer.valueOf(fields[2]); }
            catch (NumberFormatException error) {
                throw new IllegalArgumentException("Parâmetro não é um inteiro válido: '" + fields[2] + "'.");
            }
        }
        return switch (fields[0]) {
            case "light" -> {
                noParameter(parameter);
                yield new LightCommand(devices.light, operation(LightCommand.Operation.class, fields[1]));
            }
            case "fan" -> {
                noParameter(parameter);
                yield new CeilingFanCommand(devices.fan, operation(CeilingFanCommand.Operation.class, fields[1]));
            }
            case "garage" -> {
                noParameter(parameter);
                yield new GarageDoorCommand(devices.garage, operation(GarageDoorCommand.Operation.class, fields[1]));
            }
            case "tv" -> new TVCommand(devices.tv, operation(TVCommand.Operation.class, fields[1]), parameter);
            case "sound" -> new SoundCommand(devices.sound, operation(SoundCommand.Operation.class, fields[1]), parameter);
            case "hottub" -> new HottubCommand(devices.hottub, operation(HottubCommand.Operation.class, fields[1]), parameter);
            case "security" -> {
                noParameter(parameter);
                yield new SecurityControlCommand(devices.security, operation(SecurityControlCommand.Operation.class, fields[1]));
            }
            default -> throw new IllegalArgumentException("Receptor desconhecido: '" + fields[0] + "'.");
        };
    }

    private static void noParameter(Integer parameter) {
        CommandChecks.parameter(parameter, false, 0, 0);
    }

    private static <E extends Enum<E>> E operation(Class<E> type, String name) {
        try { return Enum.valueOf(type, name); }
        catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("Operação desconhecida para o receptor: '" + name + "'.");
        }
    }
}
