package woowz.game.golusand.tile.info;

public interface TSoft extends THard{
    default TMBody Body(){ return TMBody.Soft; }
}
