package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.MHard;
import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.object.color.generated.ColorF;

public class M_Iron extends MHard {
    public static M_Iron Self = new M_Iron();

    @Override public String Name(){ return "Железо"; }

    private M_Iron(){
        Render = new TMRender();
        Render.Color = new ColorF((float)211 / 255, 1);
    }

    private final TMRender Render;
    @Override public TMRender RenderProperties() { return Render; }
}
