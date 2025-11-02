package woowz.game.golusand.tile.info;

import java.util.Objects;

public abstract class Material {
    public abstract TMBody Body();

    /** Имя материала */
    public abstract String Name();

    /** Рендер */
    public abstract TMRender RenderProperties();

    /** Физические свойства */
    public abstract TMPhysic PhysicProperties();

    @Override public int hashCode() { return Objects.hash(Name()); }
    @Override public boolean equals(Object Obj) {
        if (this == Obj){ return true; }
        if (!(Obj instanceof Material Other)){ return false; }
        return Objects.equals(Name(), Other.Name());
    }

    @Override public String toString(){ return Name(); }
}
