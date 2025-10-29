package woowz.game.golusand.material;

import woowz.game.golusand.tile.info.TSoft;
import woowz.lib.object.color.generated.ColorF;

public class TI_Sand extends TSoft {
    public static TI_Sand Self = new TI_Sand();

    @Override public String Name(){ return "Песок"; }

    private final ColorF Color = new ColorF(1, 0.85f, 0.6f, 1, true);
    @Override public ColorF Color(){ return Color; }
}
