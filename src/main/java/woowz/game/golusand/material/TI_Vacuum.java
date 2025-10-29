package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.TFlow;
import woowz.game.golusand.tile.info.TMRenderType;
import woowz.lib.object.color.generated.ColorF;

public class TI_Vacuum extends TFlow {
    public static TI_Vacuum Self = new TI_Vacuum();

    @Override public String Name(){ return "Вакуум"; }

    @Override public TMRenderType RenderType(){ return TMRenderType.None; }

    @Override public ColorF Color(){ return null; }
}
