/** Testes sem dependências; falhas encerram a JVM com erro. */
public final class Verification {
    public static void main(String[] args) throws Exception {
        receivers();
        System.out.println("OK: todas as operações dos sete receptores e limites dos parâmetros.");
        commands();
        System.out.println("OK: comandos delegam todas as operações pelo controle remoto.");
    }

    private static void commands() {
        Devices d = new Devices();
        RemoteControl remote = new RemoteControl();
        for (var op : LightCommand.Operation.values()) {
            remote.press(new LightCommand(d.light, op));
            check(d.light.state().endsWith(Boolean.toString(op == LightCommand.Operation.ON)), "comando luz");
        }
        for (var op : CeilingFanCommand.Operation.values()) {
            remote.press(new CeilingFanCommand(d.fan, op));
            check(d.fan.getSpeed().name().equals(op.name()), "comando ventilador");
        }
        for (var op : GarageDoorCommand.Operation.values()) {
            remote.press(new GarageDoorCommand(d.garage, op));
            check(d.garage.state().endsWith(op == GarageDoorCommand.Operation.STOP ? "STOPPED" : op.name()), "comando garagem");
        }
        for (var op : TVCommand.Operation.values()) {
            Integer value = switch (op) { case SET_INPUT_CHANNEL -> 3; case SET_VOLUME -> 25; default -> null; };
            remote.press(new TVCommand(d.tv, op, value));
        }
        check(d.tv.state().equals("TV: ligada=false, canal=3, volume=25"), "comandos TV");
        for (var op : SoundCommand.Operation.values()) {
            remote.press(new SoundCommand(d.sound, op, op == SoundCommand.Operation.SET_VOLUME ? 30 : null));
            if (op.name().startsWith("SET_") && op != SoundCommand.Operation.SET_VOLUME) {
                check(d.sound.state().contains("fonte=" + op.name().substring(4)), "comando fonte do som");
            }
        }
        check(d.sound.state().equals("Sound: ligado=false, fonte=RADIO, volume=30"), "comandos som");
        for (var op : HottubCommand.Operation.values()) {
            remote.press(new HottubCommand(d.hottub, op, op == HottubCommand.Operation.SET_TEMPERATURE ? 38 : null));
            if (op == HottubCommand.Operation.JETS_ON) check(d.hottub.state().contains("jatos=true"), "comando jatos");
        }
        check(d.hottub.state().equals("Hottub: circulando=true, jatos=false, temperatura=38"), "comandos banheira");
        for (var op : SecurityControlCommand.Operation.values()) {
            remote.press(new SecurityControlCommand(d.security, op));
            check(d.security.state().endsWith(Boolean.toString(op == SecurityControlCommand.Operation.ARM)), "comando segurança");
        }
        expectInvalid(() -> new TVCommand(d.tv, TVCommand.Operation.SET_VOLUME));
        expectInvalid(() -> new TVCommand(d.tv, TVCommand.Operation.ON, 10));
        expectInvalid(() -> new TVCommand(d.tv, TVCommand.Operation.SET_VOLUME, 101));
        expectInvalid(() -> new SoundCommand(d.sound, SoundCommand.Operation.SET_VOLUME, -1));
        expectInvalid(() -> new HottubCommand(d.hottub, HottubCommand.Operation.SET_TEMPERATURE, 41));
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
