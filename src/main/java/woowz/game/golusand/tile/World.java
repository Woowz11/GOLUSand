package woowz.game.golusand.tile;

import woowz.game.golusand.GOLUSandException;

public class World {
    public final int Width;
    public final int Height;
    public final Tile[][] Tiles;

    public World(int Width, int Height){
        try{
            this.Width = Width; this.Height = Height;

            Tiles = new Tile[Height][Width];
            for(int Y = 0; Y < Height; Y++){
                for(int X = 0; X < Width; X++){
                    Tiles[X][Y] = new Tile(this, X, Y);
                }
            }
        } catch (Exception e) {
            throw new GOLUSandException("Не получилось создать мир!\nПараметры: " + Width + "x" + Height, e);
        }
    }

    /** Получить клетку */
    public Tile Get(int X, int Y){ if(X < 0 || X >= Width || Y < 0 || Y >= Height){ throw new GOLUSandException("Не возможно получить клетку, потому-что координаты [" + X + ", " + Y + "] выходят за пределы!"); } return Tiles[X][Y]; }
}
