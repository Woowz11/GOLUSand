package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.TMRenderType;
import woowz.game.golusand.tile.info.TSoft;
import woowz.lib.object.color.generated.ColorF;

public class TI_Empty extends TSoft {
    public static TI_Empty Self = new TI_Empty();

    @Override public String Name(){ return "Пустота"; }

    @Override public TMRenderType RenderType(){ return TMRenderType.None; }

    @Override public ColorF Color(){ return null; }
}
