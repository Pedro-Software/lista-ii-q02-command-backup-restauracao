public final class Light implements Device {
    private boolean on;

    public void on() { on = true; }
    public void off() { on = false; }
    public String id() { return "light"; }
    public String state() { return "Light: ligada=" + on; }
}
