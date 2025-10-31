package woowz.game.golusand.tile.info;

public interface TMaterial {
    TMBody Body();

    /** Имя материала */
    String Name();

    /** Рендер */
    TMRender RenderProperties();
}
