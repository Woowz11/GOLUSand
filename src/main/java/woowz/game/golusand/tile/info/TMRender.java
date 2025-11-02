package woowz.game.golusand.tile.info;

import woowz.lib.object.color.generated.ColorF;

public class TMRender {
    /** Как рендерить? */
    public TMRenderType RenderType = TMRenderType.Solid;

    /** Цвет */
    public ColorF Color = ColorF.Black;

    /** Рендерить после первого рендера? (для MFlow) */
    public boolean SecondLayer = false;

    public TMRender(Material Base){
        if(Base == null){ return; }

        if(Base instanceof MFlow){ SecondLayer = true; }
    }
}
