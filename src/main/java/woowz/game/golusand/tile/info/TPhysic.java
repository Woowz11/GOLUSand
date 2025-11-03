package woowz.game.golusand.tile.info;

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

    @Override public String toString(){ return Material.toString() + " (" + VelocityX + ":" + VelocityY + ", " + Pressure + ", " + Temperature + ")"; }
}
