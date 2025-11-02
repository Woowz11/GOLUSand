package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.MHard;
import woowz.game.golusand.tile.info.TMPhysic;
import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.object.color.generated.ColorF;

public class M_Iron extends MHard {
    public static M_Iron Self = new M_Iron();

    @Override public String Name(){ return "Железо"; }

    private M_Iron(){
        Render = new TMRender(this);
        Render.Color = new ColorF((float)211 / 255, 1);

        Physic = new TMPhysic(this);
        Physic.Movable = false;
        Physic.Density = 2;
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }

    private final TMPhysic Physic;
    @Override public TMPhysic PhysicProperties() { return Physic; }
}
