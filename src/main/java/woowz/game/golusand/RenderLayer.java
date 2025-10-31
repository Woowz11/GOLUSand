package woowz.game.golusand;

import woowz.game.golusand.tile.info.TMaterial;

public class RenderLayer {
    public RenderLayer(TMaterial Material, int Width, int Height){
        try{

        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при создании рендер слоя [" + Material + ", " + Width + "x" + Height + "]!", e);
        }
    }

    public void Render(){

    }
}
