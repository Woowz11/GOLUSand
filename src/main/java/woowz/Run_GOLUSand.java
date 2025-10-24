package woowz;

import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.action.WLGL;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.glfw.Window;
import woowz.lib.object.vector.generated.Vec2I;

public class Run_GOLUSand {
    public static void main(String[] Args) {
        WL.Logger.Start();
        try {
            WL.GLFW.Start();

            Window W = new Window();



            int i = 0;
            while (!W.ShouldClose()) {
                long FST = WL.System.CurrentTime();

                i += 1;

                Vec2I WindowSize = W.Size();

                WL.GL.Viewport(Vec2I.Zero, WindowSize);
                WindowSize.Pop();

                ColorF Background = ColorF.Pool.Push()
                        .R((float) Math.abs(Math.sin((float)i / 100)))
                        .G((float) Math.abs(Math.sin((float)i / 200)))
                        .B((float) Math.abs(Math.sin((float)i / 300)));

                WL.Render.Clear(Background);

                WL.Render.Old.Begin(WLGL.DrawMode.Quad)
                        .Color(Background.Invert())
                        .Vertex(-0.5f, 0.5f)

                        .Color(Background.Invert())
                        .Vertex(0.5f, 0.5f)

                        .Color(Background.Invert())
                        .Vertex(0.5f, -0.5f)

                        .Color(Background.Invert())
                        .Vertex(-0.5f, -0.5f)

                        .End();

                Background.Pop();

                W.Tick();

                WL.Thread.ClampFPS(120, FST);

                double DT  = WL.Thread.DeltaTime(WL.System.CurrentTime() - FST);
                double FPS = WL.Thread.FPS(DT);

                W.Title("GOLUSand: " + FPS);

                WL.GLFW.Tick();
            }
        } catch (Exception e) {
            Logger.Fatal("Произошла ошибка!", e);
        } finally {
            WL.GLFW.Stop();
        }
        WL.Logger.Stop();
    }
}
