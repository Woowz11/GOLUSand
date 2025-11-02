package woowz.game.golusand.tile.info;

public class TMPhysic {
    /** Масса */
    public float Mass = 1;
    /** Плотность материала */
    public float Density = 1;
    /** Трение поверхности материала */
    public float Friction = 0.1f;
    /** Вязкость материала (влияет на растекание) */
    public float Viscosity = 0;
    /** Максимальная скорость падения */
    public float MaxFallSpeed = 50;
    /** Множитель к гравитации */
    public float GravityScale = 1;

    /** Сдвигаемый? */
    public boolean Movable = true;

    public TMPhysic(Material M){
        if(M instanceof MFlow){
            Viscosity = 1;
        }
    }
}
