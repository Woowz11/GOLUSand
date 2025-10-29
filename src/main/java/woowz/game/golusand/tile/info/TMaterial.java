package woowz.game.golusand.tile.info;

import woowz.lib.object.color.generated.ColorF;

public abstract class TMaterial {
    abstract public TMBody Body();

    /** Имя материала */
    abstract public String Name();

    /** Как рендерить? */
    public TMRenderType RenderType(){ return TMRenderType.Solid; }

    /** Цвет */
    abstract public ColorF Color();
}
