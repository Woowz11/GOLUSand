package woowz.game.golusand.tile.info;

public class TMPhysic {
    /** Плотность материала (и масса) */
    public float Density = 1;
    /** Трение поверхности материала */
    public float Friction = 0.1f;
    /** Упругость */
    public float Bounce = 0.3f;
    /** Коэффициент демпфирования */
    public float Damping = 0.02f;
    /** Множитель передачи импульса */
    public float ImpulseTransfer = 0.5f;
    /** Вязкость материала (влияет на растекание) */
    public float Viscosity = 0;
    /** Множитель плавучести */
    public float Buoyancy = 0;
    /** Множитель к гравитации */
    public float GravityScale = 1;

    public TMPhysic(Material M){
        if(M instanceof MFlow){
            Viscosity = 1;
            Density = 0.3f;
            Buoyancy = 1;
        }
    }

    public void Empty(){
        Density = 0;
        Friction = 0;
        Bounce = 0;
        Damping = 0;
        ImpulseTransfer = 1;
        Viscosity = 0;
        Buoyancy = 0;
        GravityScale = 0;
    }
}
