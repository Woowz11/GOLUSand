package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.MFlow;
import woowz.game.golusand.tile.info.TMPhysic;
import woowz.game.golusand.tile.info.TMRender;
import woowz.game.golusand.tile.info.TMRenderType;

public class M_Vacuum extends MFlow {
    public static M_Vacuum Self = new M_Vacuum();

    @Override public String Name(){ return "Вакуум"; }

    private M_Vacuum(){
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
