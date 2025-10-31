package woowz.game.golusand;

import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.gl.Program;
import woowz.lib.object.gl.VertexConfig;
import woowz.lib.object.vector.generated.Vec2I;

public class Render {
    public static woowz.lib.object.gl.GL GL;

    public static VertexConfig VAO;
    public static Program Program;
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

    public static void Main(){
        GL.Viewport(Vec2I.Zero, Main.WindowSize);

        GL.Render.Clear(ColorF.Gray);

        Main.World.Render();
    }
}
