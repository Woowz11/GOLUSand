package woowz.game.golusand;

import woowz.lib.WL;
import woowz.lib.action.WLByte;
import woowz.lib.object.GL;
import woowz.lib.object.GLProgram;
import woowz.lib.object.Shader;
import woowz.lib.object.buffer.GLBuffer;
import woowz.lib.object.buffer.VertexConfig;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.enums.DrawMode;
import woowz.lib.object.vector.generated.Vec2I;

import java.nio.FloatBuffer;

public class Render {
    public static GL GL;

    public static VertexConfig VAO;
    public static GLProgram Program;
    public static void Start(){
        try{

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
        } catch (Exception e) {
            throw new GOLUSandException("Произошла ошибка при запуске рендера!", e);
        }
    }

    public static void Stop(){
        try{
            GL.Destroy(); GL = null;
        } catch (Exception e) {
            throw new GOLUSandException("Произошла ошибка при завершении рендера!", e);
        }
    }

    private static int i = 0;
    public static void Main(){
        i++;

        GL.Viewport(Vec2I.Zero, Main.WindowSize);

        GL.Render.Clear(ColorF.Gray);

        Program.ResetUniforms();
        Program.Push4F(Main.MyUniform.Test, (float) Math.abs(Math.sin((float) i / 100)), (float) Math.abs(Math.sin((float) i / 200)), (float) Math.abs(Math.sin((float) i / 300)), 1);

        Program.UseUniforms();
        VAO.Draw(DrawMode.Triangle, 3);
    }
}
