package woowz;

import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.glfw.Window;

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
                WL.GL.Clear((float) Math.abs(Math.sin((float)i / 100)), (float) Math.abs(Math.sin((float)i / 200)), (float) Math.abs(Math.sin((float)i / 300)), 1);

                W.Tick();

                WL.Thread.ClampFPS(60, FST);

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
