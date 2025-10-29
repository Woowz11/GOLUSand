package woowz.game.golusand;

import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.action.WLByte;
import woowz.lib.object.GL;
import woowz.lib.object.GLProgram;
import woowz.lib.object.Shader;
import woowz.lib.object.Uniform;
import woowz.lib.object.buffer.GLBuffer;
import woowz.lib.object.buffer.VertexConfig;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.enums.DrawMode;
import woowz.lib.object.enums.UniformType;
import woowz.lib.object.glfw.Window;
import woowz.lib.object.vector.generated.Vec2I;

import java.nio.FloatBuffer;

public class Main {
    public enum MyUniform implements Uniform{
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
    public static GL GL;

    public static VertexConfig VAO;
    public static GLProgram Program;
    public static void Run(String[] Args){
        WL.Logger.Start();
        try {
            WL.GLFW.Start();

            W = new Window(new Window.Config().DebugGL(true));
            GL = new GL(W.Graphic);
            W.OnClose((W_) -> {
                Logger.Info("Закрытие окна...");
                GL.Destroy(); GL = null;
            });

            GL.Debug(true).DebugWL(true).DebugRenderWL(false);

            Shader ShaderV = new Shader(GL, Shader.ShaderType.Vertex, """
#version 430 core
layout (location = 0) in vec3 aPos;

void main() {
    gl_Position = vec4(aPos, 1);
}
""");

            Shader ShaderF = new Shader(GL, Shader.ShaderType.Fragment, """
#version 430 core
out vec4 FragColor;

uniform vec4 Test;

void main() {
    FragColor = Test;
}
""");

            Program = new GLProgram(GL, ShaderV, ShaderF);
            Program.Bind();

            FloatBuffer Polygons = WL.Byte.From(new float[]{
                 0,  1, 0,
                -1, -1, 0,
                 1, -1, 0
            });

            GLBuffer VBO = new GLBuffer(GL, GLBuffer.BufferType.Float);
            VBO.Bind();
            VBO.Set(Polygons);

            VAO = new VertexConfig(GL);
            VAO.Bind();

            VAO.Add(VBO, 0, VertexConfig.Count.Three, false, 3 * WLByte.ByteSize.Float.Size, 0);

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
    public static void Tick(){
        long FST = WL.System.Time.Nanosecond();
        WL.GLFW.Tick();

        W.SizeCopy(WindowSize);

        Render();

        WL.Thread.ClampFPS(120, FST);

        double DT  = WL.Thread.DeltaTime(WL.System.Time.Nanosecond() - FST);
        double FPS = WL.Thread.FPS(DT);

        W.Title("GOLUSand: " + FPS);

        W.ShowGraphic();
    }

    private static int i = 0;
    public static void Render(){
        i++;

        GL.Viewport(Vec2I.Zero, WindowSize);

        GL.Render.Clear(ColorF.Aqua);

        Program.ResetUniforms();
        Program.Push4F(MyUniform.Test, (float) Math.abs(Math.sin((float) i / 100)), (float) Math.abs(Math.sin((float) i / 200)), (float) Math.abs(Math.sin((float) i / 300)), 1);

        Program.UseUniforms();
        VAO.Draw(DrawMode.Triangle, 3);
    }
}
