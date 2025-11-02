package woowz.game.golusand;

import woowz.game.golusand.tile.World;
import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.gl.GL;
import woowz.lib.object.glfw.Window;
import woowz.lib.object.vector.generated.Vec2D;
import woowz.lib.object.vector.generated.Vec2I;

public class Main {
    public static Window W;
    public static World World;

    public static void Run(String[] Args){
        WL.Logger.Start();
        try {
            WL.GLFW.Start();

            W = new Window(new Window.Config().DebugGL(true));
            Render.GL = new GL(W.Graphic);
            W.OnClose.Add((W_) -> {
                Logger.Info("Закрытие окна...");
                Render.Stop();
            });

            Render.Start();

            World = new World(256, 256);

            Controller.Start();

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

    public static Vec2I WindowSize      = new Vec2I();
    public static Vec2D MousePosition   = new Vec2D();
    public static Vec2D MouseDCPosition = new Vec2D();

    public static double __FPS_Timer = 100;
    public static double __FPS = -1;
    private static double DT = 1;
    public static void Tick(){
        long FST = WL.System.Time.Nanosecond();
        WL.GLFW.Tick();
        if(W.Closed()){ return; }

        W.SizeCopy   (WindowSize     );
        W.MouseCopy  (MousePosition  );
        W.MouseDCCopy(MouseDCPosition);

        Controller.Tick();
        World.Tick(DT);
        Render.Main();

        WL.Thread.ClampFPS(120, FST);

        long FET   = WL.System.Time.Nanosecond() - FST;
        DT         = WL.Thread.DeltaTime(FET, 120);
        double FPS = WL.Thread.FPS(FET);

        __FPS_Timer+=DT;
        if(__FPS_Timer > 50){
            __FPS_Timer = 0;
            __FPS = FPS;
        }

        W.Title("GOLUSand: " + __FPS + " (" + DT + ")");

        W.ShowGraphic();
    }
}
