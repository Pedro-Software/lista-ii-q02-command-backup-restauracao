public record CeilingFanCommand(CeilingFan receiver, Operation operation) implements Command {
    public enum Operation { HIGH, MEDIUM, LOW, OFF }
    public CeilingFanCommand { CommandChecks.required(receiver, operation); }

    public void execute() {
        switch (operation) {
            case HIGH -> receiver.high();
            case MEDIUM -> receiver.medium();
            case LOW -> receiver.low();
            case OFF -> receiver.off();
        }
    }
}
