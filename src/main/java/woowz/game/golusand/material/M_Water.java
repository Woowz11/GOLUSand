package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.MFlow;
import woowz.game.golusand.tile.info.TMRender;

public class M_Water extends MFlow {
    public static M_Water Self = new M_Water();

    @Override public String Name(){ return "Вода"; }

    private M_Water(){
        Render = new TMRender();
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }
}
