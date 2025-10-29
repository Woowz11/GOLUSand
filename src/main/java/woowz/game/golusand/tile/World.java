package woowz.game.golusand.tile;

import woowz.game.golusand.GOLUSException;
import woowz.game.golusand.RenderLayer;
import woowz.game.golusand.material.TI_Empty;
import woowz.game.golusand.material.TI_Iron;
import woowz.game.golusand.material.TI_Sand;
import woowz.game.golusand.material.TI_Water;
import woowz.game.golusand.tile.info.TFlow;
import woowz.game.golusand.tile.info.THard;
import woowz.game.golusand.tile.info.TMRenderType;
import woowz.game.golusand.tile.info.TMaterial;
import woowz.lib.Logger;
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

    public World Set(int X, int Y, THard Material){
        try{
            return UpdateTileRender(Get(X, Y).Set(Material));
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при установке ячейки [" + Material + "]!\nТип: Hard\nКоординаты: " + X + ", " + Y, e);
        }
    }

    public World Set(int X, int Y, TFlow Material){
        try{
            return UpdateTileRender(Get(X, Y).Set(Material));
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при установке ячейки [" + Material + "]!\nТип: Flow\nКоординаты: " + X + ", " + Y, e);
        }
    }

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


    public void DrawTileRealtime(int X, int Y, TMaterial Material){
        try {
            // Проверяем границы
            if(X < 0 || X >= Width || Y < 0 || Y >= Height) return;

            // Устанавливаем материал тайла
            if(Material instanceof THard){
                Set(X, Y, (THard) Material);
            } else if(Material instanceof TFlow){
                Set(X, Y, (TFlow) Material);
            }

            // Теперь тайл автоматически добавлен в нужный RenderLayer
            // Старый слой очищен через синхронизацию внутри UpdateTileRender
        } catch(Exception e){
            Logger.Error("Ошибка при рисовании тайла в реальном времени!", e);
        }
    }

    public World Tick(){
        int X = (int)(Math.random() * Width);
        int Y = (int)(Math.random() * Height);

        // Рисуем случайный материал
        TMaterial mat;
        switch((int)(Math.random() * 4)){
            case 0: mat = TI_Iron.Self; break;
            case 1: mat = TI_Water.Self; break;
            case 2: mat = TI_Sand.Self; break;
            default: mat = TI_Empty.Self; break;
        }

        DrawTileRealtime(X, Y, mat);

        return this;
    }
}
