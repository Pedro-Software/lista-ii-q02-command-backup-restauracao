public record SoundCommand(Sound receiver, Operation operation, Integer parameter) implements Command {
    public enum Operation { ON, OFF, SET_CD, SET_DVD, SET_RADIO, SET_VOLUME }

    public SoundCommand(Sound receiver, Operation operation) { this(receiver, operation, null); }

    public SoundCommand {
        CommandChecks.required(receiver, operation);
        CommandChecks.parameter(parameter, operation == Operation.SET_VOLUME, 0, 100);
    }

    public void execute() {
        switch (operation) {
            case ON -> receiver.on();
            case OFF -> receiver.off();
            case SET_CD -> receiver.setCd();
            case SET_DVD -> receiver.setDvd();
            case SET_RADIO -> receiver.setRadio();
            case SET_VOLUME -> receiver.setVolume(parameter);
        }
    }
}
