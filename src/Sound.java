public final class Sound implements Device {
    public enum Source { CD, DVD, RADIO }
    private boolean on;
    private Source source = Source.RADIO;
    private int volume;

    public void on() { on = true; }
    public void off() { on = false; }
    public void setCd() { source = Source.CD; }
    public void setDvd() { source = Source.DVD; }
    public void setRadio() { source = Source.RADIO; }
    public void setVolume(int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("Volume deve estar entre 0 e 100.");
        }
        this.volume = volume;
    }
    public String id() { return "sound"; }
    public String state() {
        return "Sound: ligado=" + on + ", fonte=" + source + ", volume=" + volume;
    }
}
