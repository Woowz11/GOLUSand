package woowz.game.golusand;

import woowz.game.golusand.material.M_Empty;
import woowz.game.golusand.material.M_Iron;
import woowz.game.golusand.material.M_Sand;
import woowz.lib.object.enums.KeyState;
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
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при запуске рендера!", e);
        }
    }

    public static void Tick(){
        if(!(MouseLeftKey && MouseRightKey)){
            int X = Main.World.LocalToWorld(Main.MouseDCPosition.X(), true );
            int Y = Main.World.LocalToWorld(Main.MouseDCPosition.Y(), false);

            if(MouseLeftKey){
                Main.World.Set(X, Y, M_Sand.Self);
            }else if(MouseRightKey){
                Main.World.Set(X, Y, M_Empty.Self);
            }else if(MouseMiddleKey){
                Main.World.Set(X, Y, M_Iron.Self);
            }
        }
    }
}
