package woowz.game.golusand;

import woowz.game.golusand.material.*;
import woowz.game.golusand.tile.info.Material;
import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.enums.KeyState;
import woowz.lib.object.enums.KeyboardKey;
import woowz.lib.object.enums.MouseKey;

public class Controller {

    private static boolean MouseLeftKey   = false;
    private static boolean MouseRightKey  = false;
    private static boolean MouseMiddleKey = false;
    private static boolean ShiftKey = false;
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
                        SelectMaterial(/*M_Water.Self*/M_Rock.Self);
                    }else if(Key == KeyboardKey.D4){
                        SelectMaterial(M_Rock.Self);
                    }

                    if(Key == KeyboardKey.ShiftL){ ShiftKey = true; }
                }

                if(State == KeyState.Release){ if(Key == KeyboardKey.ShiftL){ ShiftKey = false; } }
            });
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при запуске рендера!", e);
        }
    }

    public static void SelectMaterial(Material M){
        if(M == SelectedMaterial){ return; }
        SelectedMaterial = M;
        Logger.Info("Выбран материал: " + M);

        WL.System.Beep();
    }

    private static Material SelectedMaterial = M_Sand.Self;

    private static int OldMouseX = WL.Math.NaNInt;
    private static int OldMouseY = WL.Math.NaNInt;
    public static void Tick(){
        int X = Main.World.LocalToWorld(Main.MouseDCPosition.X(), true );
        int Y = Main.World.LocalToWorld(Main.MouseDCPosition.Y(), false);

        if(!(MouseLeftKey && MouseRightKey)){
            if(MouseLeftKey){
                if(ShiftKey || Main.World.Get(X, Y).Hard == M_Empty.Self) {
                    Main.World.Set(X, Y, SelectedMaterial);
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
