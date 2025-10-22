package woowz;

import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.glfw.Window;

public class Run_GOLUSand {
    public static void main(String[] Args){
        WL.Logger.Start();
        try{
            WL.GLFW.Start();

            Window W = new Window();

            while(!W.ShouldClose()){
                W.Title("SEX PRO ROROORO R -> " + Math.random());

                W.Tick();
            }

            WL.GLFW.Stop();
        }catch(Exception e){
            Logger.Fatal("Произошла ошибка!", e);
        }
        WL.Logger.Stop();
    }
}