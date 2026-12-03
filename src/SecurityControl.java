public final class SecurityControl implements Device {
    private boolean armed;

    public void arm() { armed = true; }
    public void disarm() { armed = false; }
    public String id() { return "security"; }
    public String state() { return "SecurityControl: armado=" + armed; }
}
