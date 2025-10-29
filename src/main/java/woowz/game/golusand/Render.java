package woowz.game.golusand;

import woowz.lib.object.GL;
import woowz.lib.object.GLProgram;
import woowz.lib.object.buffer.VertexConfig;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.vector.generated.Vec2I;

public class Render {
    public static GL GL;

    public static VertexConfig VAO;
    public static GLProgram Program;
    public static void Start(){
        try{
            GL.Debug(false).DebugWL(false);
        } catch (Exception e) {
            throw new GOLUSandException("Произошла ошибка при запуске рендера!", e);
        }
    }

    public static void Stop(){
        try{
            GL.Destroy(); GL = null;
        } catch (Exception e) {
            throw new GOLUSandException("Произошла ошибка при завершении рендера!", e);
        }
    }

    public static void Main(){
        GL.Viewport(Vec2I.Zero, Main.WindowSize);

        GL.Render.Clear(ColorF.Gray);

        Main.World.Render();
    }
}
