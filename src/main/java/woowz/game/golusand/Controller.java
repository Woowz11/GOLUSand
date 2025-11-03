package woowz.game.golusand;

import woowz.game.golusand.material.*;
import woowz.game.golusand.tile.Tile;
import woowz.game.golusand.tile.info.Material;
import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.enums.KeyState;
import woowz.lib.object.enums.KeyboardKey;
import woowz.lib.object.enums.MouseKey;

public class Controller {
    public static final Camera Camera = new Camera();

    private static boolean MouseLeftKey   = false;
    private static boolean MouseRightKey  = false;
    private static boolean MouseMiddleKey = false;
    private static boolean ShiftKey = false;
    private static boolean AltKey = false;
    public static void Start(){
        try{
            Main.W.OnMouseKey.Add((W_, Key, State) -> {
                if(Key == MouseKey.Left){
                    if(State == KeyState.Press){
                        MouseLeftKey = true;
                    }else if(State == KeyState.Release){
                        MouseLeftKey = false;
                    }
                }else if(Key == MouseKey.Right){
                    if(State == KeyState.Press){
                        MouseRightKey = true;
                    }else if(State == KeyState.Release){
                        MouseRightKey = false;
                    }
                }else if(Key == MouseKey.Middle){
                    if(State == KeyState.Press){
                        MouseMiddleKey = true;
                    }else if(State == KeyState.Release){
                        MouseMiddleKey = false;
                    }
                }
            });

            Main.W.OnKeyboardKey.Add((W_, Key, State) -> {
                if(State == KeyState.Press){
                    if(Key == KeyboardKey.D1){
                        SelectMaterial(M_Sand.Self);
                    }else if(Key == KeyboardKey.D2){
                        SelectMaterial(M_Iron.Self);
                    }else if(Key == KeyboardKey.D3){
                        SelectMaterial(M_Water.Self);
                    }else if(Key == KeyboardKey.D4){
                        SelectMaterial(M_Rock.Self);
                    }

                    if(Key == KeyboardKey.Space){ TimeScale(__TimeScale == 0 ? 1 : 0); }

                         if(Key == KeyboardKey.N1){ TimeScale(0.5f); }
                    else if(Key == KeyboardKey.N2){ TimeScale(1); }
                    else if(Key == KeyboardKey.N3){ TimeScale(2); }

                    if(Key == KeyboardKey.ShiftL){ ShiftKey = true; }
                    if(Key == KeyboardKey.AltL){ AltKey = true; }

                    if(Key == KeyboardKey.Home){
                        Camera.Reset();
                    }
                }

                if(State == KeyState.Release){
                    if(Key == KeyboardKey.ShiftL){ ShiftKey = false; }
                    if(Key == KeyboardKey.AltL){ AltKey = false; }
                }
            });
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при запуске рендера!", e);
        }
    }

    private static void CameraMovement(){
        boolean D = Main.W.KeyboardKeyPressed(KeyboardKey.D) || Main.W.KeyboardKeyPressed(KeyboardKey.Right);
        boolean A = Main.W.KeyboardKeyPressed(KeyboardKey.A) || Main.W.KeyboardKeyPressed(KeyboardKey.Left );
        boolean W = Main.W.KeyboardKeyPressed(KeyboardKey.W) || Main.W.KeyboardKeyPressed(KeyboardKey.Up   );
        boolean S = Main.W.KeyboardKeyPressed(KeyboardKey.S) || Main.W.KeyboardKeyPressed(KeyboardKey.Down );

        int MoveX = ((D || A) && !(D && A)) ? (D ? 1 : -1): 0;
        int MoveY = ((W || S) && !(W && S)) ? (W ? 1 : -1): 0;

        float Speed = 1 * Camera.Zoom;

        Camera.X += (float) MoveX * Speed;
        Camera.Y += (float) MoveY * Speed;

        boolean P = Main.W.KeyboardKeyPressed(KeyboardKey.Plus );
        boolean M = Main.W.KeyboardKeyPressed(KeyboardKey.Minus);

        float ZoomSpeed = 0.01f;

        float MoveZoom = ((P || M) && !(P && M)) ? (P ? 1 - ZoomSpeed : 1 + ZoomSpeed) : 1;

        Camera.Zoom *= MoveZoom;

        Camera.Zoom = WL.Math.Clamp(Camera.Zoom, 0.1f, 10);
    }

    public static void SelectMaterial(Material M){
        if(M == SelectedMaterial){ return; }
        SelectedMaterial = M;
        Logger.Info("Выбран материал: " + M);

        WL.System.Beep();
    }

    public static void TimeScale(float TimeScale){
        if(TimeScale == __TimeScale){ return; }
        __TimeScale = TimeScale;
        Main.World.TimeScale = TimeScale;
        Logger.Info("Установлена скорость времени: " + TimeScale);

        WL.System.Beep();
    }
    private static float __TimeScale = 1;

    private static Material SelectedMaterial = M_Sand.Self;

    private static int OldMouseX = WL.Math.NaNInt;
    private static int OldMouseY = WL.Math.NaNInt;
    public static void Tick(){
        CameraMovement();

        int X = Main.World.LocalToWorld(Main.MouseDCPosition.X(), true );
        int Y = Main.World.LocalToWorld(Main.MouseDCPosition.Y(), false);

        if(!(MouseLeftKey && MouseRightKey)){
            if(MouseLeftKey){
                if(ShiftKey || Main.World.Get(X, Y).PHard.Material == M_Empty.Self) {
                    Main.World.Set(X, Y, SelectedMaterial);

                    if(AltKey){
                        Tile T = Main.World.Get(X, Y);
                        T.PHard.VelocityX += (float) (Math.random() - 0.5f) * 25;
                        T.PHard.VelocityY += (float) (Math.random() - 0.5f) * 25;
                    }
                }
            }else if(MouseRightKey) {
                Main.World.Set(X, Y, M_Empty.Self);
            }else if(MouseMiddleKey) {
                Main.World.Set(X, Y, M_Vacuum.Self);
            }
        }

        if(OldMouseX != X || OldMouseY != Y){
            if(!(OldMouseX == WL.Math.NaNInt && OldMouseY == WL.Math.NaNInt)){
                Render.SelectionLayer.RemoveTile(OldMouseX, OldMouseY);
            }
            OldMouseX = X; OldMouseY = Y;
            Render.SelectionLayer.AddTile(X, Y);
        }
    }
}
