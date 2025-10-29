package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.TFlow;
import woowz.lib.object.color.generated.ColorF;

public class TI_Water extends TFlow {
    public static TI_Water Self = new TI_Water();

    @Override public String Name(){ return "Вода"; }

    private final ColorF Color = new ColorF(0.56f, 0.73f, 1, 0.5f, true);
    @Override public ColorF Color(){ return Color; }
}
