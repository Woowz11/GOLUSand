package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.THard;
import woowz.game.golusand.tile.info.TMRender;

public class M_Iron implements THard {
    public static M_Iron Self = new M_Iron();

    @Override public String Name(){ return "Железо"; }

    private M_Iron(){
        Render = new TMRender();
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }
}
