public record LightCommand(Light receiver, Operation operation) implements Command {
    public enum Operation { ON, OFF }
    public LightCommand { CommandChecks.required(receiver, operation); }

    public void execute() {
        switch (operation) {
            case ON -> receiver.on();
            case OFF -> receiver.off();
        }
    }
}
