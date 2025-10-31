package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.TMRender;
import woowz.game.golusand.tile.info.TSoft;

public class M_Sand implements TSoft {
    public static M_Sand Self = new M_Sand();

    @Override public String Name(){ return "Песок"; }

    private M_Sand(){
        Render = new TMRender();
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }
}
