public final class Hottub implements Device {
    private boolean circulating;
    private boolean jets;
    private int temperature = 20;

    public void circulate() { circulating = true; }
    public void jetsOn() { jets = true; }
    public void jetsOff() { jets = false; }
    public void setTemperature(int temperature) {
        if (temperature < 10 || temperature > 40) {
            throw new IllegalArgumentException("Temperatura deve estar entre 10 e 40 graus.");
        }
        this.temperature = temperature;
    }
    public String id() { return "hottub"; }
    public String state() {
        return "Hottub: circulando=" + circulating + ", jatos=" + jets
                + ", temperatura=" + temperature;
    }
}
