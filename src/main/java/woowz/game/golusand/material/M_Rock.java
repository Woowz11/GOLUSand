package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.MHard;
import woowz.game.golusand.tile.info.TMPhysic;
import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.object.color.generated.ColorF;

public class M_Rock extends MHard {
    public static M_Rock Self = new M_Rock();

    @Override public String Name(){ return "Булыжник"; }

    private M_Rock(){
        Render = new TMRender(this);
        Render.Color = new ColorF((float)96 / 255, 1);

        Physic = new TMPhysic(this);
        Physic.Density = 2;
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }

    private final TMPhysic Physic;
    @Override public TMPhysic PhysicProperties() { return Physic; }
}
