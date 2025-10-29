package woowz.game.golusand.tile.info;

public abstract class TMaterial {
    abstract public TMBody Body();

    /** Имя материала */
    abstract public String Name();

    /** Как рендерить? */
    public TMRenderType RenderType(){ return TMRenderType.Solid; }
}
