public final class TV implements Device {
    private boolean on;
    private int inputChannel = 1;
    private int volume;

    public void on() { on = true; }
    public void off() { on = false; }
    public void setInputChannel(int channel) {
        if (channel < 1) throw new IllegalArgumentException("Canal deve ser positivo.");
        inputChannel = channel;
    }
    public void setVolume(int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("Volume deve estar entre 0 e 100.");
        }
        this.volume = volume;
    }
    public String id() { return "tv"; }
    public String state() {
        return "TV: ligada=" + on + ", canal=" + inputChannel + ", volume=" + volume;
    }
}
