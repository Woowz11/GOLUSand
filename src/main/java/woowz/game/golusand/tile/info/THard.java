package woowz.game.golusand.tile.info;

public interface THard extends TMaterial{
    default TMBody Body(){ return TMBody.Hard; }
}
