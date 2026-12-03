public final class CeilingFan implements Device {
    public enum Speed { OFF, LOW, MEDIUM, HIGH }
    private Speed speed = Speed.OFF;

    public void high() { speed = Speed.HIGH; }
    public void medium() { speed = Speed.MEDIUM; }
    public void low() { speed = Speed.LOW; }
    public void off() { speed = Speed.OFF; }
    public Speed getSpeed() { return speed; }
    public String id() { return "fan"; }
    public String state() { return "CeilingFan: velocidade=" + getSpeed(); }
}
