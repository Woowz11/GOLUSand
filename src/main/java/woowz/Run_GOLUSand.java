package woowz;

import com.sun.jna.Pointer;
import woowz.lib.Logger;
import woowz.lib.WL;
import woowz.lib.action.WLByte;
import woowz.lib.action.WLGL;
import woowz.lib.object.GLProgram;
import woowz.lib.object.Shader;
import woowz.lib.object.buffer.GLBuffer;
import woowz.lib.object.buffer.VertexConfig;
import woowz.lib.object.color.generated.ColorF;
import woowz.lib.object.glfw.Window;
import woowz.lib.object.vector.generated.Vec2I;

import java.nio.FloatBuffer;

public class Run_GOLUSand {
    public static void main(String[] Args) {
        WL.Logger.Start();
        try {
            WL.GLFW.Start();

            Window W = new Window(new Window.Config().DebugGL(true));

            WL.GL.Start();

            Pointer pointer = WL.GL.NA.glGetString(WL.GL.NA.VERSION);

            System.out.println("GL Version: " + pointer.getString(0, "ANSII"));

            WL.GL.Debug(true);

            /* --------- */

            Shader SV = new Shader(Shader.ShaderType.Vertex, """
#version 330 core
layout(location = 0) in vec3 aPos;
void main() {
    gl_Position = vec4(aPos, 1.0);
}
""");

            Shader SF = new Shader(Shader.ShaderType.Fragment, """
#version 330 core
out vec4 FragColor;
void main() {
    FragColor = vec4(1.0, 0.5, 0.2, 1.0); // оранжевый цвет
}
""");

            GLProgram P = new GLProgram(SV, SF);
            P.Bind();

            /* --------- */

            FloatBuffer Vert = WL.Byte.From(new float[]{
                    0, 1, 0,
                    -1, -1, 0,
                    1, -1, 0
            });

            VertexConfig VAO = new VertexConfig();
            VAO.Bind();

            GLBuffer VBO = new GLBuffer(GLBuffer.BufferType.Float);
            VBO.Bind();
            VBO.Set(WL.Byte.Size(Vert), Vert);

            VAO.Add(VBO, 0, VertexConfig.Count.Three, false, 3 * WLByte.ByteSize.Float.Size, 0);

            /* --------- */

            int i = 0;
            while (!W.ShouldClose()) {
                long FST = WL.System.CurrentTime();

                i += 1;

                Vec2I WindowSize = W.Size();

                WL.GL.Viewport(Vec2I.Zero, WindowSize);
                WindowSize.Pop();

                ColorF Background = ColorF.Pool.Push()
                        .R((float) Math.abs(Math.sin((float)i / 100)))
                        .G((float) Math.abs(Math.sin((float)i / 200)))
                        .B((float) Math.abs(Math.sin((float)i / 300)));

                WL.Render.Clear(Background);

                VAO.Draw(WLGL.DrawMode.Triangle, 3);

                Background.Pop();

                W.Tick();

                WL.Thread.ClampFPS(120, FST);

                double DT  = WL.Thread.DeltaTime(WL.System.CurrentTime() - FST);
                double FPS = WL.Thread.FPS(DT);

                W.Title("GOLUSand: " + FPS);

                WL.GLFW.Tick();
            }
        } catch (Exception e) {
            Logger.Fatal("Произошла ошибка!", e);
        } finally {
            WL.GL.Stop();
            WL.GLFW.Stop();
        }
        WL.Logger.Stop();
    }
}
