package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.MSoft;
import woowz.game.golusand.tile.info.TMRender;
import woowz.game.golusand.tile.info.TMRenderType;

public class M_Empty extends MSoft {
    public static M_Empty Self = new M_Empty();

    @Override public String Name(){ return "Пустота"; }

    private M_Empty(){
        Render = new TMRender();
        Render.RenderType = TMRenderType.None;
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }
}
