package woowz.game.golusand.tile;

import woowz.game.golusand.GOLUSException;
import woowz.game.golusand.material.M_Empty;
import woowz.game.golusand.material.M_Vacuum;
import woowz.game.golusand.tile.info.MFlow;
import woowz.game.golusand.tile.info.MHard;
import woowz.game.golusand.tile.info.TMPhysic;
import woowz.game.golusand.tile.info.TPhysic;
import woowz.lib.WL;
import woowz.lib.object.vector.generated.Vec2F;

public class Tile {
    public final World World;

    /** Твёрдое, не попускающее жидкость и газ (металл, камень) |ИЛИ| Сыпучее, пропускающее жидкость и газ (земля, песок, дерево) */
    public MHard Hard;

    /** Жидкость, газ, очень мелкое (вода, воздух, водород, молоко) */
    public MFlow Flow;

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

    public Tile Set(MHard Material){
        Hard = Material;
        Reset();
        return this;
    }

    public Tile Set(MFlow Material){
        Flow = Material;
        Reset();
        return this;
    }

    public Tile __UpdatePhysic(World W, double DT){
        try{
            TMPhysic P = Hard.PhysicProperties();

            if(P.GravityScale == 0){ return this; }

            Vec2F Gravity = W.Gravity(X, Y);

            Physic.VelocityX += Gravity.X() * (float) DT;
            Physic.VelocityY += Gravity.Y() * (float) DT;

            int XZnak = WL.Math.Znak(Physic.VelocityX);
            int YZnak = WL.Math.Znak(Physic.VelocityY);

            Physic.VelocityX = Math.min(Math.abs(Physic.VelocityX), P.MaxFallSpeed) * XZnak;
            Physic.VelocityY = Math.min(Math.abs(Physic.VelocityY), P.MaxFallSpeed) * YZnak;

            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при расчёте физики ячейки [" + this + "]!", e);
        }
    }

    public Tile __UpdateMovement(World W, double DT){
        try{
            if(!Hard.PhysicProperties().Movable){ return this; }

            float MoveX = (Physic.VelocityX * (float) DT) / 10;
            float MoveY = (Physic.VelocityY * (float) DT) / 10;

            int Steps = Math.round(Math.max(Math.abs(MoveX), Math.abs(MoveY)));
            if(Steps == 0){ Steps = 1; }

            float StepX = MoveX / Steps;
            float StepY = MoveY / Steps;

            Tile Other = this;
            int NextX = X;
            int NextY = Y;
            for(int i = 0; i < Steps; i++){
                NextX = WL.Math.Clamp(Math.round(NextX + StepX), 0, W.Width  - 1);
                NextY = WL.Math.Clamp(Math.round(NextY + StepY), 0, W.Height - 1);

                Tile NextTile = W.Get(NextX, NextY);

                if(!NextTile.__CanPutted(this)){ break; }

                Other = NextTile;
            }

            if(Other == this){ return this; }

            W.SwapHard(this, Other);

            Physic.VelocityX = 0;
            Physic.VelocityY = 0;
            Other.Physic.VelocityX = 0;
            Other.Physic.VelocityY = 0;

            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при расчёте движения ячейки [" + this + "]!", e);
        }
    }

    /** Эта клетка может сдвинуться от другой клетки? */
    public boolean __CanPutted(Tile Other){
        if(Hard == M_Empty.Self){ return true; }

        TMPhysic      P = Hard.PhysicProperties();
        TMPhysic OtherP = Other.Hard.PhysicProperties();

        return OtherP.Density > P.Density && P.Movable;
    }

    @Override public int hashCode() { return 31 * X + Y; }
    @Override public boolean equals(Object Obj) {
        if (this == Obj){ return true; }
        if (!(Obj instanceof Tile Other)){ return false; }
        return Other.X == X && Other.Y == Y;
    }

    @Override public String toString(){ return "Tile(" + X + ":" + Y + ", " + Hard + ", " + Flow + ")"; }
}
