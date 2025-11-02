package woowz.game.golusand.tile.info;

import woowz.game.golusand.tile.Tile;

public class TPhysic {
    public final Tile Tile;

    public float VelocityX;
    public float VelocityY;

    public float Pressure;

    public float Temperature;

    public TPhysic(Tile Parent){ this.Tile = Parent; }
}
