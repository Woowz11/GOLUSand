package woowz.game.golusand;

import woowz.game.golusand.material.*;
import woowz.game.golusand.tile.info.Material;
import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.enums.KeyState;
import woowz.lib.object.enums.KeyboardKey;
import woowz.lib.object.enums.MouseKey;

public class Controller {

    private static boolean MouseLeftKey   = false;
    private static boolean MouseRightKey  = false;
    private static boolean MouseMiddleKey = false;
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
                    }
                }
            });

            TMRender SelectionRender = new TMRender();
            SelectionRender.Color = new ColorF(1, 0.5f, 0, 1);
            SelectionRenderLayer = new RenderLayer("Выбор клетки", SelectionRender, Main.W.W(), Main.W.H());
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при запуске рендера!", e);
        }
    }

    public static RenderLayer SelectionRenderLayer;

    public static void SelectMaterial(Material M){
        if(M == SelectedMaterial){ return; }
        SelectedMaterial = M;
        Logger.Info("Выбран материал: " + M);
    }

    private static Material SelectedMaterial = M_Sand.Self;

    private static int OldMouseSelectionPositionX = WL.Math.NaNInt;
    private static int OldMouseSelectionPositionY = WL.Math.NaNInt;
    public static void Tick(){
        int X = Main.World.LocalToWorld(Main.MouseDCPosition.X(), true );
        int Y = Main.World.LocalToWorld(Main.MouseDCPosition.Y(), false);

        if(!(MouseLeftKey && MouseRightKey)){
            if(MouseLeftKey){
                Main.World.Set(X, Y, SelectedMaterial);
            }else if(MouseRightKey) {
                Main.World.Set(X, Y, M_Empty.Self);
            }else if(MouseMiddleKey) {
                Main.World.Set(X, Y, M_Vacuum.Self);
            }
        }

        if(OldMouseSelectionPositionX != X || OldMouseSelectionPositionY != Y){
            if(!(OldMouseSelectionPositionX == WL.Math.NaNInt && OldMouseSelectionPositionY == WL.Math.NaNInt)){
                SelectionRenderLayer.RemoveTile(OldMouseSelectionPositionX, OldMouseSelectionPositionY);
            }
            OldMouseSelectionPositionX = X; OldMouseSelectionPositionY = Y;
            SelectionRenderLayer.AddTile(X, Y);
        }
    }
}
