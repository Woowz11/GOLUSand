package woowz.game.golusand;

import woowz.game.golusand.tile.World;
import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.object.gl.GL;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.vector.generated.Vec2I;

public class Render {
    public static GL GL;

    public static void Start(){
        try{
            GL.Debug(false).DebugWL(false);
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при запуске рендера!", e);
        }
    }

    public static void Stop(){
        try{
            GL.Destroy(); GL = null;
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при завершении рендера!", e);
        }
    }

    public static void ApplyWorld(World W){
        TMRender SelectionRender = new TMRender(null);
        SelectionRender.Color = new ColorF(1, 0.2f);
        SelectionLayer = new RenderLayer("Выбор области", SelectionRender, W.Width, W.Height);
    }
    public static RenderLayer SelectionLayer;

    public static void Main(){
        GL.Viewport(Vec2I.Zero, Main.WindowSize);

        GL.Render.Clear(ColorF.Gray);

        Main.World.Render();

        SelectionLayer.Render();
    }
}
