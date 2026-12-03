public final class GarageDoor implements Device {
    public enum Movement { UP, DOWN, STOPPED }
    private Movement movement = Movement.STOPPED;

    public void up() { movement = Movement.UP; }
    public void down() { movement = Movement.DOWN; }
    public void stop() { movement = Movement.STOPPED; }
    public String id() { return "garage"; }
    public String state() { return "GarageDoor: movimento=" + movement; }
}
