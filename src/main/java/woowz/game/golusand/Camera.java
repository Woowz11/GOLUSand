package woowz.game.golusand;

public class Camera {
    public float X;
    public float Y;
    public float Zoom = 1;

    public Camera Reset(){
        X = 0; Y = 0; Zoom = 1;
        return this;
    }
}
