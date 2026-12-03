public record SecurityControlCommand(SecurityControl receiver, Operation operation) implements Command {
    public enum Operation { ARM, DISARM }
    public SecurityControlCommand { CommandChecks.required(receiver, operation); }

    public void execute() {
        switch (operation) {
            case ARM -> receiver.arm();
            case DISARM -> receiver.disarm();
        }
    }
}
