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

            while (!W.ShouldClose()) {
                long FST = WL.System.CurrentTime();

                WL.GL.NA.glClearColor(1,0,0,1);
                WL.GL.NA.glClear(0x00004000);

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
