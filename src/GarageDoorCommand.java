public record GarageDoorCommand(GarageDoor receiver, Operation operation) implements Command {
    public enum Operation { UP, DOWN, STOP }
    public GarageDoorCommand { CommandChecks.required(receiver, operation); }

    public void execute() {
        switch (operation) {
            case UP -> receiver.up();
            case DOWN -> receiver.down();
            case STOP -> receiver.stop();
        }
    }
}
