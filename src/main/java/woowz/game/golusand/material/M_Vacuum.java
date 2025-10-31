package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.TFlow;
import woowz.game.golusand.tile.info.TMRender;
import woowz.game.golusand.tile.info.TMRenderType;

public class M_Vacuum implements TFlow {
    public static M_Vacuum Self = new M_Vacuum();

    @Override public String Name(){ return "Вакуум"; }

    private M_Vacuum(){
        Render = new TMRender();
        Render.RenderType = TMRenderType.None;
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }
}
