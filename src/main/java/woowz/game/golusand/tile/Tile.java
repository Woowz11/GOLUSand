package woowz.game.golusand.tile;

import woowz.game.golusand.GOLUSException;
import woowz.game.golusand.material.M_Empty;
import woowz.game.golusand.material.M_Vacuum;
import woowz.game.golusand.tile.info.MFlow;
import woowz.game.golusand.tile.info.MHard;
import woowz.game.golusand.tile.info.TPhysic;

public class Tile {
    public final World W;

    public TPhysic<MHard> PHard;
    public TPhysic<MFlow> PFlow;

    public TPhysic Physic(TPhysic Other){
        return Other.Material instanceof MFlow ? PFlow : PHard;
    }

    public final int X;
    public final int Y;

    public Tile(World W, int X, int Y){
        this.W = W;

        this.X = X; this.Y = Y;

        this.PHard = new TPhysic<>(M_Empty.Self);
        this.PFlow = new TPhysic<>(M_Vacuum.Self);
    }

    public Tile Set(MHard Material){
        PHard.Material = Material;
        PHard.Reset();
        return this;
    }

    public Tile Set(MFlow Material){
        PFlow.Material = Material;
        PFlow.Reset();
        return this;
    }

    public Tile __UpdatePhysic(float DT){
        try{
            if(DT == 0){ return this; }

            PHard.UpdatePhysic(W, DT, this);
            PFlow.UpdatePhysic(W, DT, this);

            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при расчёте физики ячейки [" + this + "]!", e);
        }
    }

    public Tile __UpdateMovement(float DT){
        try{
            if(DT == 0){ return this; }

            PHard.UpdateMovement(W, DT, this);
            PFlow.UpdateMovement(W, DT, this);

            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при расчёте движения ячейки [" + this + "]!", e);
        }
    }

    @Override public int hashCode() { return 31 * X + Y; }
    @Override public boolean equals(Object Obj) {
        if (this == Obj){ return true; }
        if (!(Obj instanceof Tile Other)){ return false; }
        return Other.X == X && Other.Y == Y;
    }

    @Override public String toString(){ return "Tile(" + X + ":" + Y + ", " + PHard + ", " + PFlow + ")"; }
}
