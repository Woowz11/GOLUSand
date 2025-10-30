package woowz.game.golusand.tile;

import woowz.game.golusand.GOLUSException;
import woowz.game.golusand.Main;
import woowz.game.golusand.RenderLayer;
import woowz.game.golusand.material.TI_Empty;
import woowz.game.golusand.material.TI_Sand;
import woowz.game.golusand.tile.info.TFlow;
import woowz.game.golusand.tile.info.THard;
import woowz.game.golusand.tile.info.TMRenderType;
import woowz.game.golusand.tile.info.TMaterial;
import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.exception.IncorrectException;

import java.util.HashMap;
import java.util.Map;

public class World {
    public final int Width;
    public final int Height;
    private final Tile[][] Tiles;

    public World(int Width, int Height){
        try {
            if(Width <= 0 || Height <= 0){ throw new IncorrectException("Ширина <= 0 или высота <= 0!"); }

            this.Width = Width;
            this.Height = Height;

            Tiles = new Tile[Height][Width];
            for (int Y = 0; Y < Height; Y++) {
                for (int X = 0; X < Width; X++) {
                    Tiles[Y][X] = new Tile(this, X, Y);
                }
            }

            Logger.Info("Создан мир [" + Width + "x" + Height + "]!");
        } catch (Exception e) {
            throw new GOLUSException("Не получилось создать мир!\nПараметры: " + Width + "x" + Height, e);
        }
    }

    public World CheckBounds(int X, int Y){ if(X < 0 || X >= Width || Y < 0 || Y >= Height){ throw new GOLUSException("Координаты [" + X + ":" + Y + " < 0:0 || " + X + ":" + Y + " >= " + Width + ":" + Height + "] выходят за пределы!"); } return this; }

    /** Получить клетку */
    public Tile Get(int X, int Y){ CheckBounds(X, Y); return Tiles[Y][X]; }

    /** Установить клетку */
    public World Set(int X, int Y, THard Material){
        try{
            return UpdateTileRender(Get(X, Y).Set(Material));
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при установке ячейки [" + Material + "]!\nТип: Hard\nКоординаты: " + X + ", " + Y, e);
        }
    }

    /** Установить клетку */
    public World Set(int X, int Y, TFlow Material){
        try{
            return UpdateTileRender(Get(X, Y).Set(Material));
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при установке ячейки [" + Material + "]!\nТип: Flow\nКоординаты: " + X + ", " + Y, e);
        }
    }

    /** Установить клетку */
    public World Set(int X, int Y, THard Hard, TFlow Flow){ return Set(X, Y, Hard).Set(X, Y, Flow); }

    private final Map<TMaterial, RenderLayer> Layers = new HashMap<>();

    public RenderLayer GetOrCreateLayer(TMaterial Material){
        try{
            RenderLayer Layer = Layers.get(Material);
            if(Layer == null){
                Layer = new RenderLayer(Material, Width, Height);
                Layers.put(Material, Layer);
            }
            return Layer;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при получении-создании рендер слоя для [" + Material + "]!", e);
        }
    }

    public World UpdateTileRender(Tile T){
        for(RenderLayer Layer : Layers.values()){ Layer.RemoveTile(T.X, T.Y); }

        return UpdateTileRender(T.Hard, T).UpdateTileRender(T.Flow, T);
    }

    public World UpdateTileRender(TMaterial Material, Tile T){
        try{
            if(Material.RenderType() == TMRenderType.None){ return this; }

            RenderLayer Layer = GetOrCreateLayer(Material);

            Layer.AddTile(T.X, T.Y, Material.Color().R(), Material.Color().G(), Material.Color().B(), Material.Color().A());

            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при обновлении рендера ячейки [" + T + "]!\nМатериал: " + Material, e);
        }
    }

    public World Render(){
        try{
            for(RenderLayer Layer : Layers.values()){
                Layer.Render();
            }
            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка во время рендера мира!", e);
        }
    }


    /** Переводит локальную координату (-1.0 - 1.0) в мировую координату (0 - Width) */
    public int LocalToWorld(double V, boolean ThatX){ return WL.Math.Clamp((int)((V+1)/2 * (ThatX ? Width : Height)), 0, (ThatX ? Width : Height) - 1); }

    public World Tick(){
        int X = LocalToWorld(Main.MouseDCPosition.X(), true);
        int Y = LocalToWorld(Main.MouseDCPosition.Y(), true);

        Set(X, Y, Get(X, Y).Hard.equals(TI_Empty.Self) ? TI_Sand.Self : TI_Empty.Self);

        return this;
    }
}
