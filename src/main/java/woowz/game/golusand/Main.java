package woowz.game.golusand;

import woowz.game.golusand.tile.World;
import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.enums.UniformType;
import woowz.lib.object.gl.GL;
import woowz.lib.object.gl.Uniform;
import woowz.lib.object.glfw.Window;
import woowz.lib.object.vector.generated.Vec2D;
import woowz.lib.object.vector.generated.Vec2I;

public class Main {
    public enum MyUniform implements Uniform {
        Test("Test", UniformType.Vec4F);

        private final String Name;
        private final UniformType Type;
        MyUniform(String Name, UniformType Type){ this.Name = Name; this.Type = Type; }

        @Override public String Name() {
            return Name;
        }

        @Override public UniformType Type() {
            return Type;
        }

        @Override public Object Default() {
            return null;
        }
    }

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

            Controller.Start();

            Render.Start();

            World = new World(100, 5);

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

    public static int    __FPS_Timer = 100;
    public static double __FPS = -1;
    public static void Tick(){
        long FST = WL.System.Time.Nanosecond();
        WL.GLFW.Tick();
        if(W.Closed()){ return; }

        W.SizeCopy   (WindowSize     );
        W.MouseCopy  (MousePosition  );
        W.MouseDCCopy(MouseDCPosition);

        Controller.Tick();
        World.Tick();
        Render.Main();

        WL.Thread.ClampFPS(120, FST);

        double DT  = WL.Thread.DeltaTime(WL.System.Time.Nanosecond() - FST);
        double FPS = WL.Thread.FPS(DT);

        __FPS_Timer++;
        if(__FPS_Timer > 50){
            __FPS_Timer = 0;
            __FPS = FPS;
        }

        W.Title("GOLUSand: " + __FPS + " (" + DT + ")");

        W.ShowGraphic();
    }
}
