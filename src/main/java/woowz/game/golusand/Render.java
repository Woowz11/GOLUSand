package woowz.game.golusand;

import woowz.lib.object.gl.GL;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.vector.generated.Vec2I;

public class Render {
    public static GL GL;

    public static void Start(){
        try{
            GL.Debug(false).DebugWL(false);

            GL.NA.glEnable(GL.NA.BLEND);
            GL.NA.glBlendFunc(GL.NA.SRC_ALPHA, GL.NA.ONE_MINUS_SRC_ALPHA);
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

    public static void Main(){
        GL.Viewport(Vec2I.Zero, Main.WindowSize);

        GL.Render.Clear(ColorF.Gray);

        Main.World.Render();
    }
}
