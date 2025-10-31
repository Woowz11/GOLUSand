package woowz.game.golusand.tile.info;

public interface TFlow extends TMaterial{
    default TMBody Body(){ return TMBody.Flow; }
}
