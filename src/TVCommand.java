public record TVCommand(TV receiver, Operation operation, Integer parameter) implements Command {
    public enum Operation { ON, OFF, SET_INPUT_CHANNEL, SET_VOLUME }

    public TVCommand(TV receiver, Operation operation) { this(receiver, operation, null); }

    public TVCommand {
        CommandChecks.required(receiver, operation);
        boolean needsValue = operation == Operation.SET_INPUT_CHANNEL || operation == Operation.SET_VOLUME;
        CommandChecks.parameter(parameter, needsValue,
                operation == Operation.SET_INPUT_CHANNEL ? 1 : 0,
                operation == Operation.SET_INPUT_CHANNEL ? Integer.MAX_VALUE : 100);
    }

    public void execute() {
        switch (operation) {
            case ON -> receiver.on();
            case OFF -> receiver.off();
            case SET_INPUT_CHANNEL -> receiver.setInputChannel(parameter);
            case SET_VOLUME -> receiver.setVolume(parameter);
        }
    }
}
