package woowz.game.golusand.tile;

import woowz.game.golusand.material.M_Empty;
import woowz.game.golusand.material.M_Vacuum;
import woowz.game.golusand.tile.info.TFlow;
import woowz.game.golusand.tile.info.THard;
import woowz.game.golusand.tile.info.TPhysic;

public class Tile {
    public final World World;

    /** Твёрдое, не попускающее жидкость и газ (металл, камень) |ИЛИ| Сыпучее, пропускающее жидкость и газ (земля, песок, дерево) */
    public THard Hard;

    /** Жидкость, газ, очень мелкое (вода, воздух, водород, молоко) */
    public TFlow Flow;

    /** Физика клетки */
    public final TPhysic Physic;

    public final int X;
    public final int Y;
    public Tile(World World, int X, int Y){
        this.World = World;

        this.X = X; this.Y = Y;

        this.Hard = M_Empty.Self;
        this.Flow = M_Vacuum.Self;

        this.Physic = new TPhysic(this);
    }

    /** Установить дефолтные значения для этого материала */
    public Tile Reset(){
        return this;
    }

    public Tile Set(THard Material){
        Hard = Material;
        Reset();
        return this;
    }

    public Tile Set(TFlow Material){
        Flow = Material;
        Reset();
        return this;
    }
}
