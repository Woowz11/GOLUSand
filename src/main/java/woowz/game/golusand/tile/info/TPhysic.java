package woowz.game.golusand.tile.info;

import woowz.game.golusand.GOLUSException;
import woowz.game.golusand.tile.Tile;
import woowz.game.golusand.tile.World;
import woowz.lib.WL;
import woowz.lib.object.vector.generated.Vec2F;

public class TPhysic<M extends Material> {
    /** Привязанный материал */
    public M Material;
    /** Это текучее? */
    public boolean ThatFlow(){ return Material instanceof MFlow; }

    public TPhysic(M Material){
        this.Material = Material;
        Reset();
    }

    public float VelocityX;
    public float VelocityY;

    public float Pressure;

    public float Temperature;

    public void Reset(){
        VelocityX = 0;
        VelocityY = 0;
        Pressure = 0;
        Temperature = 0;
    }

    public void UpdatePhysic(World W, float DT, Tile T){
        try{
            TMPhysic P = Material.PhysicProperties();

            if(P.GravityScale != 0) {
                Vec2F Gravity = W.Gravity(T.X, T.Y);

                VelocityX += Gravity.X() * DT * P.GravityScale;
                VelocityY += Gravity.Y() * DT * P.GravityScale;
            }

            VelocityX *= 0.99f;
            VelocityY *= 0.99f;

        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при расчёте физики [" + this + "]!", e);
        }
    }

    public void UpdateMovement(World W, float DT, Tile T){
        try{
            TMPhysic P = Material.PhysicProperties();

            float NX = T.X + VelocityX * DT;
            float NY = T.Y * VelocityY * DT;

            int IX = (int)Math.floor(NX);
            int IY = (int)Math.floor(NY);

            IX = WL.Math.Clamp(IX, 0, W.Width  - 1);
            IY = WL.Math.Clamp(IY, 0, W.Height - 1);

            Tile Target = W.Get(IX, IY);
            if(Target == T){ return; }

            TPhysic<M> O  = Target.Physic(this);
            TMPhysic   OP = O.Material.PhysicProperties();

            float  Mass =  P.Density;
            float OMass = OP.Density;

            float DX = VelocityX - O.VelocityX;
            float DY = VelocityY - O.VelocityY;

            if(Mass > OMass * 1.2f){
                O.VelocityX += DX * (Mass / (Mass + OMass)) * OP.ImpulseTransfer;
                O.VelocityY += DY * (Mass / (Mass + OMass)) * OP.ImpulseTransfer;

                VelocityX -= DX * (OMass / (Mass + OMass)) * P.ImpulseTransfer;
                VelocityY -= DY * (OMass / (Mass + OMass)) * P.ImpulseTransfer;

                Swap(W, O, T.X, T.Y, Target.X, Target.Y);
            }else if(Mass < OMass * 0.8f){
                VelocityX += DX * (Mass / (Mass + OMass)) * P.ImpulseTransfer;
                VelocityY += DY * (Mass / (Mass + OMass)) * P.ImpulseTransfer;

                O.VelocityX -= DX * (OMass / (Mass + OMass)) * OP.ImpulseTransfer;
                O.VelocityY -= DY * (OMass / (Mass + OMass)) * OP.ImpulseTransfer;
            }else{
                VelocityX = -VelocityX * P.Bounce;
                VelocityY = -VelocityY * P.Bounce;
            }

            VelocityX *= (1f -  P.Damping);
            VelocityY *= (1f -  P.Damping);
            O.VelocityX *= (1f - OP.Damping);
            O.VelocityY *= (1f - OP.Damping);
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при расчёте движения [" + this + "]!", e);
        }
    }

    public void Swap(World W, TPhysic<M> Other, int X, int Y, int OX, int OY){
        M Material = Other.Material;
        float VelocityX = Other.VelocityX;
        float VelocityY = Other.VelocityY;
        float Pressure = Other.Pressure;
        float Temperature = Other.Temperature;

        Other.Material = this.Material;
        Other.VelocityX = this.VelocityX;
        Other.VelocityY = this.VelocityY;
        Other.Pressure = this.Pressure;
        Other.Temperature = this.Temperature;

        this.Material = Material;
        this.VelocityX = VelocityX;
        this.VelocityY = VelocityY;
        this.Pressure = Pressure;
        this.Temperature = Temperature;

        W.UpdateTileRender();

        W.AddTileToRender(Other.Material, X, Y);
        W.AddTileToRender(this.Material , OX, OY);
    }

    @Override public String toString(){ return Material.toString() + " (" + VelocityX + ":" + VelocityY + ", " + Pressure + ", " + Temperature + ")"; }
}
