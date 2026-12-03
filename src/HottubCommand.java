public record HottubCommand(Hottub receiver, Operation operation, Integer parameter) implements Command {
    public enum Operation { CIRCULATE, JETS_ON, JETS_OFF, SET_TEMPERATURE }

    public HottubCommand(Hottub receiver, Operation operation) { this(receiver, operation, null); }

    public HottubCommand {
        CommandChecks.required(receiver, operation);
        CommandChecks.parameter(parameter, operation == Operation.SET_TEMPERATURE, 10, 40);
    }

    public void execute() {
        switch (operation) {
            case CIRCULATE -> receiver.circulate();
            case JETS_ON -> receiver.jetsOn();
            case JETS_OFF -> receiver.jetsOff();
            case SET_TEMPERATURE -> receiver.setTemperature(parameter);
        }
    }
}
