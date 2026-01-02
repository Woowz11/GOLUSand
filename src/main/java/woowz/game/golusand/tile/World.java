package woowz.game.golusand.tile;

import woowz.game.golusand.Controller;
import woowz.game.golusand.GOLUSException;
import woowz.game.golusand.Render;
import woowz.game.golusand.RenderLayer;
import woowz.game.golusand.tile.info.*;
import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.exception.IncorrectException;
import woowz.lib.object.vector.generated.Vec2F;

import java.util.HashMap;
import java.util.Map;

public class World {
    public final int Width;
    public final int Height;
    private final Tile[][] Tiles;

    /** Скорость времени */
    public float TimeScale = 1;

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

            Render.ApplyWorld(this);

            Logger.Info("Создан мир [" + Width + "x" + Height + "]!");
        } catch (Exception e) {
            throw new GOLUSException("Не получилось создать мир!\nПараметры: " + Width + "x" + Height, e);
        }
    }

    public World CheckBounds(int X, int Y){ if(X < 0 || X >= Width || Y < 0 || Y >= Height){ throw new GOLUSException("Координаты [" + X + ":" + Y + " < 0:0 || " + X + ":" + Y + " >= " + Width + ":" + Height + "] выходят за пределы!"); } return this; }

    /** Получить клетку */
    public Tile Get(int X, int Y){ CheckBounds(X, Y); return Tiles[Y][X]; }

    /** Установить клетку */
    public World Set(int X, int Y, MHard Material){
        try{
            Tile T = Get(X, Y).Set(Material);
            return UpdateTileRender(T.PHard.Material, T.PFlow.Material, T.X, T.Y);
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при установке ячейки [" + Material + "]!\nТип: Hard\nКоординаты: " + X + ", " + Y, e);
        }
    }

    /** Установить клетку */
    public World Set(int X, int Y, MFlow Material){
        try{
            Tile T = Get(X, Y).Set(Material);
            return UpdateTileRender(T.PHard.Material, T.PFlow.Material, T.X, T.Y);
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при установке ячейки [" + Material + "]!\nТип: Flow\nКоординаты: " + X + ", " + Y, e);
        }
    }

    /** Установить клетку */
    public World Set(int X, int Y, Material Material){
        if(Material instanceof MHard Hard){ return Set(X, Y, Hard); }else{ MFlow Flow = (MFlow) Material; return Set(X, Y, Flow); }
    }

    /** Установить клетку */
    public World Set(int X, int Y, MHard Hard, MFlow Flow){ return Set(X, Y, Hard).Set(X, Y, Flow); }

    private final Map<Material, RenderLayer> Layers = new HashMap<>();

    public RenderLayer GetOrCreateLayer(Material Material){
        try{
            RenderLayer Layer = Layers.get(Material);
            if(Layer == null){
                Layer = new RenderLayer(Material.Name(), Material.RenderProperties(), Width, Height);
                Layers.put(Material, Layer);
            }
            return Layer;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при получении-создании рендер слоя для [" + Material + "]!", e);
        }
    }

    public World UpdateTileRender(MHard Hard, MFlow Flow, int X, int Y){
        for(RenderLayer Layer : Layers.values()){ Layer.RemoveTile(X, Y); }

        return AddTileToRender(Hard, X, Y).AddTileToRender(Flow, X, Y);
    }

    public World AddTileToRender(Material Material, int X, int Y){
        try{
            if(Material.RenderProperties().RenderType == TMRenderType.None){ return this; }

            RenderLayer Layer = GetOrCreateLayer(Material);

            Layer.AddTile(X, Y);

            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при обновлении рендера ячейки [" + X + ", " + Y + "]!\nМатериал: " + Material, e);
        }
    }

    public World Render(){
        try{
            for(RenderLayer Layer : Layers.values()){
                if(Layer.RenderProperties.SecondLayer){ continue; }
                Layer.Render();
            }
            for(RenderLayer Layer : Layers.values()){
                if(!Layer.RenderProperties.SecondLayer){ continue; }
                Layer.Render();
            }
            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка во время рендера мира!", e);
        }
    }

    /** Переводит локальную координату (-1.0 - 1.0) в мировую координату (0 - Width) */
    public int LocalToWorld(double V, boolean ThatX){
        final int Size = ThatX ? Width : Height;
        final float Camera = ThatX ? Controller.Camera.X : Controller.Camera.Y;
        final float Zoom = Controller.Camera.Zoom;

        float Half = (float) Size / 2;
        float World = Camera + ((float) V * Half) * Zoom;

        return WL.Math.Clamp((int)Math.round(World + (float) Size / 2 - 0.5f), 0, Size - 1);
    }

    /** Возвращает гравитацию в указанной точке */
    public Vec2F Gravity(int X, int Y){
        return GravityCache.X(0).Y(-9.8f);
    }
    private final Vec2F GravityCache = new Vec2F();

    private float DT = WL.Math.NaNFloat;
    public World Tick(){
        long FST = WL.System.Time.Nanosecond();

        if(DT != WL.Math.NaNFloat) {

            float LocalDT = DT * TimeScale;
            for (int Y = 0; Y < Height; Y++) {
                for (int X = 0; X < Width; X++) {
                    Get(X, Y).__UpdatePhysic(LocalDT);
                }
            }

            for (int Y = 0; Y < Height; Y++) {
                for (int X = 0; X < Width; X++) {
                    Get(X, Y).__UpdateMovement(LocalDT);
                }
            }
        }

        DT = (float) WL.Thread.DeltaTimeReal(WL.System.Time.Nanosecond() - FST) * 100;
        return this;
    }
}
