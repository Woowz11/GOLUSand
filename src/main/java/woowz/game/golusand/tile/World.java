package woowz.game.golusand.tile;

import woowz.game.golusand.GOLUSandException;
import woowz.game.golusand.RenderLayer;
import woowz.lib.Logger;
import woowz.lib.exception.IncorrectException;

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

            TestRL = new RenderLayer("Test", Width, Height);

            int center = Width / 2;
            for (int x = 0; x < Width; x++) {
                TestRL.AddTile(x, center, 1, 0, 0, 1);
            }
            for (int y = 0; y < Height; y++){
                if(y == center){ continue; }
                TestRL.AddTile(center, y, 0, 0, 1, 1);
            }

            TestRL.UpdateBuffer();
        } catch (Exception e) {
            throw new GOLUSandException("Не получилось создать мир!\nПараметры: " + Width + "x" + Height, e);
        }
    }

    private RenderLayer TestRL;

    /** Получить клетку */
    public Tile Get(int X, int Y){ if(X < 0 || X >= Width || Y < 0 || Y >= Height){ throw new GOLUSandException("Не возможно получить клетку, потому-что координаты [" + X + ", " + Y + "] выходят за пределы!"); } return Tiles[Y][X]; }

    public World Render(){
        try{
            TestRL.Render();
            return this;
        } catch (Exception e) {
            throw new GOLUSandException("Произошла ошибка во время рендера мира!", e);
        }
    }
}
