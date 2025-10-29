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
            for(int y = 0; y < Height; y++){
                for(int x = 0; x < Width; x++){
                    Tiles[x][y] = new Tile();
                }
            }
        } catch (Exception e) {
            throw new GOLUSandException("Не получилось создать мир!\nПараметры: " + Width + "x" + Height, e);
        }
    }

    /** Получить клетку */
    public Tile Get(int X, int Y){ if(X < 0 || X >= Width || Y < 0 || Y >= Height){ throw new GOLUSandException("Не возможно получить клетку, потому-что координаты [" + X + ", " + Y + "] выходят за пределы!"); } return Tiles[X][Y]; }
}
