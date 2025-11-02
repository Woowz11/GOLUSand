package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.TMPhysic;
import woowz.game.golusand.tile.info.TMRender;
import woowz.game.golusand.tile.info.MSoft;
import woowz.lib.object.color.generated.ColorF;

public class M_Sand extends MSoft {
    public static M_Sand Self = new M_Sand();

    @Override public String Name(){ return "Песок"; }

    private M_Sand(){
        Render = new TMRender(this);
        Render.Color = new ColorF((float)247 / 255, (float)228 / 255, (float)173 / 255, 1);

        Physic = new TMPhysic(this);
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }

    private final TMPhysic Physic;
    @Override public TMPhysic PhysicProperties() { return Physic; }
}
