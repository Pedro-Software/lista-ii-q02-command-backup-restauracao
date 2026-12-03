import java.util.List;

/** Cada instância cria os sete receptores no estado padrão. */
public final class Devices {
    public final Light light = new Light();
    public final CeilingFan fan = new CeilingFan();
    public final GarageDoor garage = new GarageDoor();
    public final TV tv = new TV();
    public final Sound sound = new Sound();
    public final Hottub hottub = new Hottub();
    public final SecurityControl security = new SecurityControl();

    public List<String> states() {
        return List.of(light.state(), fan.state(), garage.state(), tv.state(),
                sound.state(), hottub.state(), security.state());
    }
}
