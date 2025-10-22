package woowz;

import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.glfw.Window;

public class Run_GOLUSand {
    public static void main(String[] Args){
        WL.Logger.Start();
        try{
            WL.GLFW.Start();

            /*Window W1 = new Window();
            Window W2 = new Window();
            Window W3 = new Window();*/

            for(int x = 0; x < 10; x++){
                for(int y = 0; y < 10; y++){
                    new Window().Position(x * 150, 50 + y * 100);
                }
            }

            boolean hasactive = true;
            while(hasactive){
                hasactive = WL.GLFW.WindowsTick((W) -> {
                    W.Title("SEX PRO ROROORO R -> " + W.X() + ":" + W.Y() + " | " + W.W() + "x" + W.H());

                    W.Tick();

                    if(Math.random() > 0.995){ W.Close(); }
                });

                WL.GLFW.Tick();
            }

            WL.GLFW.Stop();
        }catch(Exception e){
            Logger.Fatal("Произошла ошибка!", e);
        }
        WL.Logger.Stop();
    }
}