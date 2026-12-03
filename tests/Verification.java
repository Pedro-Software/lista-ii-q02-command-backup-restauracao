/** Testes sem dependências; falhas encerram a JVM com erro. */
public final class Verification {
    public static void main(String[] args) throws Exception {
        receivers();
        System.out.println("OK: todas as operações dos sete receptores e limites dos parâmetros.");
    }

    private static void receivers() {
        Devices d = new Devices();
        check(d.states().size() == 7, "sete receptores");
        d.light.on(); check(d.light.state().equals("Light: ligada=true"), "luz ligada");
        d.light.off(); check(d.light.state().equals("Light: ligada=false"), "luz desligada");
        d.fan.high(); check(d.fan.getSpeed() == CeilingFan.Speed.HIGH, "ventilador alto");
        d.fan.medium(); check(d.fan.getSpeed() == CeilingFan.Speed.MEDIUM, "ventilador médio");
        d.fan.low(); check(d.fan.getSpeed() == CeilingFan.Speed.LOW, "ventilador baixo");
        d.fan.off(); check(d.fan.getSpeed() == CeilingFan.Speed.OFF, "ventilador desligado");
        d.garage.up(); check(d.garage.state().endsWith("UP"), "subir garagem");
        d.garage.down(); check(d.garage.state().endsWith("DOWN"), "descer garagem");
        d.garage.stop(); check(d.garage.state().endsWith("STOPPED"), "parar garagem");
        d.tv.on(); d.tv.setInputChannel(3); d.tv.setVolume(25);
        check(d.tv.state().equals("TV: ligada=true, canal=3, volume=25"), "TV com parâmetros");
        d.tv.off(); check(d.tv.state().contains("ligada=false"), "TV desligada");
        d.sound.on(); d.sound.setCd(); d.sound.setVolume(30);
        check(d.sound.state().equals("Sound: ligado=true, fonte=CD, volume=30"), "som CD");
        d.sound.setDvd(); check(d.sound.state().contains("fonte=DVD"), "som DVD");
        d.sound.setRadio(); check(d.sound.state().contains("fonte=RADIO"), "som rádio");
        d.sound.off(); check(d.sound.state().contains("ligado=false"), "som desligado");
        d.hottub.circulate(); d.hottub.jetsOn(); d.hottub.setTemperature(38);
        check(d.hottub.state().equals("Hottub: circulando=true, jatos=true, temperatura=38"), "banheira");
        d.hottub.jetsOff(); check(d.hottub.state().contains("jatos=false"), "jatos desligados");
        d.security.arm(); check(d.security.state().endsWith("true"), "armar segurança");
        d.security.disarm(); check(d.security.state().endsWith("false"), "desarmar segurança");
        expectInvalid(() -> d.tv.setInputChannel(0));
        expectInvalid(() -> d.tv.setVolume(-1));
        expectInvalid(() -> d.tv.setVolume(101));
        expectInvalid(() -> d.sound.setVolume(-1));
        expectInvalid(() -> d.sound.setVolume(101));
        expectInvalid(() -> d.hottub.setTemperature(9));
        expectInvalid(() -> d.hottub.setTemperature(41));
    }

    private static void expectInvalid(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Era esperada uma rejeição de parâmetro inválido.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
