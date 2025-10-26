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
            WL.GLFW.Start();

            final int WINDOW_COUNT = 10;
            Window[] windows = new Window[WINDOW_COUNT];
            GL[] gls = new GL[WINDOW_COUNT];

            int startX = 0;
            int startY = 500;
            int stepX  = 210;

            for(int i = 0; i < WINDOW_COUNT; i++){
                windows[i] = new Window();
                gls[i] = new GL(windows[i].ID);

                int width = 200;
                int height = 200;
                windows[i].Size(width, height);

                int posX = startX + i * stepX;
                int posY = startY;
                windows[i].Position(posX, posY);
            }

            Window WShared = new Window(new Window.Config().ContextGL(windows[0]));

            int i = 0;
            double FPS = -1;
            boolean b = false;

            while(!b){
                long FST = WL.System.CurrentTime();
                i++;

                double finalFPS = FPS;
                int finalI = i;

                b = WL.GLFW.WindowsTick((W, i_) -> {
                    int index = -1;
                    boolean shared = false;
                    for(int j = 0; j < WINDOW_COUNT; j++){
                        if(W == windows[j]){ index = j; break; }
                    }
                    if(index == -1){
                        if(W != WShared){ return; }else{ shared = true; }
                    };

                    W.Context();

                    GL GL = gls[shared ? 0 : index];

                    ColorF Background = shared ? ColorF.Pool.Push().Red() : ColorF.Pool.Push()
                            .R((float) Math.abs(Math.sin((float) finalI / (100 + index*10))))
                            .G((float) Math.abs(Math.sin((float) finalI / (200 + index*5))))
                            .B((float) Math.abs(Math.sin((float) finalI / (300 + index*3))));

                    GL.Render.Clear(Background);
                    Background.Pop();

                    W.Title("Window " + (shared ? "shared" : index) + ": " + finalFPS);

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
