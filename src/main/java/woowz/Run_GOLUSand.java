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

            int startX = 0;        // начальная координата X
            int startY = 500;        // координата Y для всех окон
            int stepX  = 210;        // шаг между окнами (ширина + отступ)

            // Создаем окна и GL контексты
            for(int i = 0; i < WINDOW_COUNT; i++){
                windows[i] = new Window();
                WL.GLFW.VSync(false); // можно менять отдельно для каждого окна
                gls[i] = new GL();

                int width = 200;
                int height = 200;
                windows[i].Size(width, height);

                int posX = startX + i * stepX;
                int posY = startY;
                windows[i].Position(posX, posY);
            }

            int i = 0;
            double FPS = -1;
            boolean b = false;

            while(!b){
                long FST = WL.System.CurrentTime();
                i++;

                double finalFPS = FPS;
                int finalI = i;

                b = WL.GLFW.WindowsTick((W) -> {
                    int index = -1;
                    for(int j = 0; j < WINDOW_COUNT; j++){
                        if(W == windows[j]){ index = j; break; }
                    }
                    if(index == -1) return;

                    GL GL = gls[index];

                    W.Context(); // делаем контекст текущим

                    ColorF Background = ColorF.Pool.Push()
                            .R((float) Math.abs(Math.sin((float) finalI / (100 + index*10))))
                            .G((float) Math.abs(Math.sin((float) finalI / (200 + index*5))))
                            .B((float) Math.abs(Math.sin((float) finalI / (300 + index*3))));

                    if(index % 2 == 1){ Background.Invert(); }

                    GL.Render.Clear(Background);
                    Background.Pop();

                    W.Title("Window " + index + ": " + finalFPS);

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
