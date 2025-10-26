package woowz.game.golusand;

import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.GL;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.glfw.Window;
import woowz.lib.object.vector.generated.Vec2I;

public class Main {
    public static Window W;
    public static GL GL;

    public static void Run(String[] Args){
        WL.Logger.Start();
        try {
            WL.GLFW.Start();

            W = new Window();
            GL = new GL(W.GL);
            W.OnClose((W_) -> {
                Logger.Info("Закрытие окна...");
                GL.Destroy(); GL = null;
            });

            while(!W.ShouldClose()){
                Tick();
            }

        } catch (Exception e) {
            Logger.Fatal("Произошла ошибка!", e);
        } finally {
            WL.GLFW.Stop(); W = null;
        }
        WL.Logger.Stop();
    }

    public static Vec2I WindowSize;
    public static void Tick(){
        long FST = WL.System.CurrentTime();

        WindowSize = W.Size();

        Render();

        WL.Thread.ClampFPS(120, FST);

        double DT  = WL.Thread.DeltaTime(WL.System.CurrentTime() - FST);
        double FPS = WL.Thread.FPS(DT);

        W.Title("GOLUSand: " + FPS);

        W.Tick();

        WL.GLFW.Tick();

        WindowSize.Pop();
    }

    public static void Render(){
        GL.Viewport(Vec2I.Zero, WindowSize);

        GL.Render.Clear(ColorF.Aqua);
    }
}
