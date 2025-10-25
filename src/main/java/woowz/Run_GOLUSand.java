package woowz;

import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.GL;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.glfw.Window;

public class Run_GOLUSand {
    public static void main(String[] Args) {
        WL.Logger.Start();
        try {
            /*WL.GLFW.Start();

            Window W = new Window(new Window.Config().DebugGL(true));

            int i = 0;
            while (!W.ShouldClose()) {
                long FST = WL.System.CurrentTime();

                i += 1;

                Vec2I WindowSize = W.Size();

                WindowSize.Pop();

                ColorF Background = ColorF.Pool.Push()
                        .R((float) Math.abs(Math.sin((float)i / 100)))
                        .G((float) Math.abs(Math.sin((float)i / 200)))
                        .B((float) Math.abs(Math.sin((float)i / 300)));

                WL.Render.Clear(Background);
                Background.Pop();

                W.Tick();

                WL.Thread.ClampFPS(120, FST);

                double DT  = WL.Thread.DeltaTime(WL.System.CurrentTime() - FST);
                double FPS = WL.Thread.FPS(DT);

                W.Title("GOLUSand: " + FPS);

                WL.GLFW.Tick();
            }*/

            WL.GLFW.Start();

            Window W0 = new Window();
            WL.GLFW.VSync(false);
            GL GL0 = new GL();

            Window W1 = new Window();
            WL.GLFW.VSync(false);
            GL GL1 = new GL();

            int i = 0;
            double FPS = -1;
            boolean b = false;
            while(!b){
                long FST = WL.System.CurrentTime();

                i++;

                double finalFPS = FPS;
                int finalI = i;
                b = WL.GLFW.WindowsTick((W) -> {
                    GL GL;
                    boolean FIRST = W == W0;
                    if(FIRST){ GL = GL0; }else{ GL = GL1; }

                    W.Context();

                    ColorF Background = ColorF.Pool.Push()
                            .R((float) Math.abs(Math.sin((float) finalI / 100)))
                            .G((float) Math.abs(Math.sin((float) finalI / 200)))
                            .B((float) Math.abs(Math.sin((float) finalI / 300)));

                    if(!FIRST){ Background.Invert(); }

                    GL.Render.Clear(Background);

                    Background.Pop();

                    W.Title((FIRST ? 0 : 1) + ": " + finalFPS);

                    W.Tick();
                });

                WL.Thread.ClampFPS(120, FST);

                double DT  = WL.Thread.DeltaTime(WL.System.CurrentTime() - FST);
                FPS = WL.Thread.FPS(DT);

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
