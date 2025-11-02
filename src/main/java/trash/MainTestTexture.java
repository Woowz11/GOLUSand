package trash;

import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.enums.*;
import woowz.lib.object.gl.*;
import woowz.lib.object.glfw.Window;
import woowz.lib.object.massive.generated.MassiveFloat;
import woowz.lib.object.massive.generated.MassiveShort;
import woowz.lib.object.vector.generated.Vec2I;

public class MainTestTexture {
    public static Window W;
    public static GL GL;

    public enum MyUniform implements Uniform {
        Texture("Texture", UniformType.Texture);

        private final String Name;
        private final UniformType Type;
        MyUniform(String Name, UniformType Type){ this.Name = Name; this.Type = Type; }
        @Override public String Name() { return Name; }
        @Override public UniformType Type() { return Type; }
        @Override public Object Default() { return null; }
    }

    public static void Run(String[] Args){
        WL.Logger.Start();
        try {
            WL.GLFW.Start();

            W = new Window(new Window.Config().DebugGL(true));
            GL = new GL(W.Graphic);
            W.OnClose.Add((W_) -> {
                Logger.Info("Закрытие окна...");
                GL.Destroy();
            });

            Shader ShaderV = new Shader(GL, ShaderType.Vertex, """
#version 430 core
layout (location = 0) in vec2 Pos;
out vec2 TexCoord;

void main() {
    gl_Position = vec4(Pos, 0, 1);
    TexCoord = Pos * 0.5 + 0.5;
}
""");
            Shader ShaderF = new Shader(GL, ShaderType.Fragment, """
#version 430 core
out vec4 FragColor;
uniform sampler2D Texture;
in vec2 TexCoord;

void main() {
    FragColor = texture(Texture, TexCoord);
}
""");
            Program = new Program(GL, ShaderV, ShaderF);
            Program.Bind();
            Program.PushT(MyUniform.Texture, 0);
            Program.UseUniforms();

            MassiveFloat Squad = new MassiveFloat(new float[]{
                    -1, -1,
                     1, -1,
                     1,  1,

                     1,  1,
                    -1,  1,
                    -1, -1
            });

            Buffer VBO = new Buffer(GL, BufferType.Float);
            VBO.Bind();
            VBO.Set(Squad);

            VAO = new VertexConfig(GL);
            VAO.Bind();

            VAO.Add(VBO, 0, DataCount.Two, 2, 0);

            /* ======================================================== */

            Texture Texture = new Texture(GL, TextureType.Plane);
            Texture.Bind(0);

            Texture.Filter(TextureFilter.Pixel /*TextureFilter.Smooth*/);
            Texture.Wrap(TextureWrap.Tiles);

            /*
            // ПРОСТО ЦВЕТА
            Texture.Size(3, 3);
            Texture.PixelsType(Format.RGBA_B);

            byte I = (byte)255;

            MassiveByte Pixels = new MassiveByte(new byte[]{
                    I,0,0,I,   0,I,0,I,   0,0,I,I,
                    I,I,0,I,   0,I,I,I,   I,0,I,I,
                    I,I,I,I,   I,I,I,I,   I,I,I,I,
            });
            WL.Byte.Flip(Pixels, 3, 3, 4, false, true);
            */

            /*
            // ЛИЦО
            Texture.Size(4, 4);
            Texture.PixelsType(Format.RGBA_B);

            byte I = (byte)255;

            MassiveByte Pixels = new MassiveByte(new byte[]{
                    I,I,I,I,   0,0,0,0,   0,0,0,0,   I,I,I,I,
                    0,0,0,0,   0,0,0,0,   0,0,0,0,   0,0,0,0,
                    I,I,I,I,   0,0,0,0,   0,0,0,0,   I,I,I,I,
                    0,0,0,0,   I,I,I,I,   I,I,I,I,   0,0,0,0,
            });
            WL.Byte.Flip(Pixels, 4, 4, 4, false, true);
            */

            /*
            // ПРОСТО ЦВЕТА (FLOAT)
            Texture.Size(4, 4);
            Texture.PixelsType(Format.RGBA_F);

            MassiveFloat Pixels = new MassiveFloat(new float[]{
                    1,1,1,1,   0.9f,0.9f,0.9f,1,   0.8f,0.8f,0.8f,1,   0.7f,0.7f,0.7f,1,
                    0.3f,0.3f,0.3f,1,   0.4f,0.4f,0.4f,1,   0.5f,0.5f,0.5f,1,   0.6f,0.6f,0.6f,1,
                    0.2f,0.2f,0.2f,1,   0.1f,0.1f,0.1f,1,   0,0,0,1,   1,0.5f,0,1,
                    1,1,1,1,   1,1,1,1,   1,1,1,1,   1,1,1,1,
            });
            WL.Byte.Flip(Pixels, 4, 4, 4, false, true);
             */

            Texture.Size(4, 4);
            Texture.PixelsType(Format.RGBA_S);

            MassiveShort Pixels = new MassiveShort();
            for(int i = 0; i < 4 * 4; i++){
                short max = (short) 0xFFFF;
                Pixels.Put(new short[]{ max, (short) ((int)(Math.random() * 65535) & max), 0, max }, i * 4);
            }
            WL.Byte.Flip(Pixels, 4, 4, 4, false, true);

            Texture.Set(Pixels);

            /* ======================================================== */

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

    public static Vec2I WindowSize = new Vec2I();
    public static int    __FPS_Timer = 100;
    public static double __FPS = -1;
    public static void Tick(){
        long FST = WL.System.Time.Nanosecond();
        WL.GLFW.Tick();
        if(W.Closed()){ return; }

        W.SizeCopy(WindowSize);

        Render();

        WL.Thread.ClampFPS(120, FST);

        long FET = WL.System.Time.Nanosecond() - FST;
        double DT  = WL.Thread.DeltaTime(FET, 120);
        double FPS = WL.Thread.FPS(FET);

        __FPS_Timer++;
        if(__FPS_Timer > 50){
            __FPS_Timer = 0;
            __FPS = FPS;
        }

        W.Title("Test: " + __FPS + " (" + DT + ")");

        W.ShowGraphic();
    }

    public static Program      Program;
    public static VertexConfig VAO    ;

    public static void Render(){
        GL.Viewport(Vec2I.Zero, WindowSize);

        GL.Render.Clear(ColorF.Gray);
        
        VAO.Draw(DrawMode.Triangle, 6);
    }
}
