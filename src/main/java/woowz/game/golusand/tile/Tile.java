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
    public TPhysic PhysicHard = new TPhysic();
    public TPhysic PhysicFlow = new TPhysic();

    public final int X;
    public final int Y;

    public Tile(World World, int X, int Y){
        this.World = World;

        this.X = X; this.Y = Y;

        this.Hard = M_Empty.Self;
        this.Flow = M_Vacuum.Self;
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

    public Tile __UpdatePhysic(World W, float DT){
        try{
            if(DT == 0){ return this; }

            TMPhysic P = Hard.PhysicProperties();

            if(P.GravityScale == 0){ return this; }

            Vec2F Gravity = W.Gravity(X, Y);

            PhysicHard.VelocityX += Gravity.X() * DT;
            PhysicHard.VelocityY += Gravity.Y() * DT;

            int XZnak = WL.Math.Znak(PhysicHard.VelocityX);
            int YZnak = WL.Math.Znak(PhysicHard.VelocityY);

            PhysicHard.VelocityX = Math.min(Math.abs(PhysicHard.VelocityX), P.MaxFallSpeed) * XZnak;
            PhysicHard.VelocityY = Math.min(Math.abs(PhysicHard.VelocityY), P.MaxFallSpeed) * YZnak;

            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при расчёте физики ячейки [" + this + "]!", e);
        }
    }

    public Tile __UpdateMovement(World W, float DT){
        try{
            if(DT == 0){ return this; }

            TMPhysic P = Hard.PhysicProperties();
            if(!P.Movable){ return this; }

            float MoveX = (PhysicHard.VelocityX * DT);
            float MoveY = (PhysicHard.VelocityY * DT);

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

            TMPhysic OP = Other.Hard.PhysicProperties();

            float DampingFactor = 0.001f;
            float MassFactor = OP.Density / (P.Density + OP.Density);
            float CollisionDamping = DampingFactor * MassFactor;

            PhysicHard.VelocityX = (1 - CollisionDamping);
            PhysicHard.VelocityY = (1 - CollisionDamping);

            Other.PhysicHard.VelocityX *= (1 - CollisionDamping);
            Other.PhysicHard.VelocityY *= (1 - CollisionDamping);

            return this;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при расчёте движения ячейки [" + this + "]!", e);
        }
    }

    /** Эта клетка может сдвинуться от другой клетки? */
    public boolean __CanPutted(Tile Other){
        if(Hard == M_Empty.Self){ return true; }

        TMPhysic  P = Hard.PhysicProperties();
        TMPhysic OP = Other.Hard.PhysicProperties();

        return OP.Density > P.Density && P.Movable;
    }

    @Override public int hashCode() { return 31 * X + Y; }
    @Override public boolean equals(Object Obj) {
        if (this == Obj){ return true; }
        if (!(Obj instanceof Tile Other)){ return false; }
        return Other.X == X && Other.Y == Y;
    }

    @Override public String toString(){ return "Tile(" + X + ":" + Y + ", " + Hard + ", " + Flow + ")"; }
}
