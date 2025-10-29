package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.THard;
import woowz.lib.object.color.generated.ColorF;

public class TI_Iron extends THard {
    public static TI_Iron Self = new TI_Iron();

    @Override public String Name(){ return "Железо"; }

    private final ColorF Color = new ColorF(0.82f, 0.82f, 0.82f, 1, true);
    @Override public ColorF Color(){ return Color; }
}
