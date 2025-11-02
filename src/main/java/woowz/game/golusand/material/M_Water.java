package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.MFlow;
import woowz.game.golusand.tile.info.TMPhysic;
import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.object.color.generated.ColorF;

public class M_Water extends MFlow {
    public static M_Water Self = new M_Water();

    @Override public String Name(){ return "Вода"; }

    private M_Water(){
        Render = new TMRender(this);
        Render.Color = new ColorF((float)116 / 255, (float)186 / 255, (float)247 / 255, (float)101 / 255);

        Physic = new TMPhysic(this);
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }

    private final TMPhysic Physic;
    @Override public TMPhysic PhysicProperties() { return Physic; }
}
