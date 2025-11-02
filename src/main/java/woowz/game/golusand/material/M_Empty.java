package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.MSoft;
import woowz.game.golusand.tile.info.TMPhysic;
import woowz.game.golusand.tile.info.TMRender;
import woowz.game.golusand.tile.info.TMRenderType;

public class M_Empty extends MSoft {
    public static M_Empty Self = new M_Empty();

    @Override public String Name(){ return "Пустота"; }

    private M_Empty(){
        Render = new TMRender(this);
        Render.RenderType = TMRenderType.None;

        Physic = new TMPhysic(this);
        Physic.Mass = 0;
        Physic.Density = 0;
        Physic.Friction = 0;
        Physic.Viscosity = 0;
        Physic.MaxFallSpeed = 0;
        Physic.GravityScale = 0;
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }

    private final TMPhysic Physic;
    @Override public TMPhysic PhysicProperties() { return Physic; }
}
