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
import java.util.Random;

public class StressMain {
    // настройка: сколько треугольников рисовать
    // Можно увеличивать, но учти память: каждый треугольник = 3 вершины, каждая вершина = 6 float (pos.xyz + color.rgb)
    // floatsTotal = TRIANGLES * 3 * 6
    // bytes = floatsTotal * 4
    private static final int TRIANGLES = 200000; // стартовое значение (20k треугольников)
    // Пример оценки: 20k * 3 * 6 = 360k floats = 1.44 MB (в байтах ~1.44MB?) -> на самом деле 360k * 4 = 1.44MB, ок.
    // Увеличь до 200k если хочешь жёстче, но следи за GPU/CPU и выделением памяти.

    public enum MyUniform implements Uniform{
        Time("uTime", UniformType.Float);

        private final String Name;
        private final UniformType Type;
        MyUniform(String Name, UniformType Type){ this.Name = Name; this.Type = Type; }
        @Override public String Name() { return Name; }
        @Override public UniformType Type() { return Type; }
        @Override public Object Default() { return 0f; }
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
            GL = new GL(W.GL);
            W.OnClose((W_) -> {
                Logger.Info("Закрытие окна...");
                GL.Destroy(); GL = null;
            });

            // включим отладку WL (не путать с GL debug) для логов
            GL.Debug(true).DebugWL(true).DebugRenderWL(false);

            // Вершинный шейдер: position + color атрибуты (layout location 0 и 1)
            Shader shaderV = new Shader(GL, Shader.ShaderType.Vertex, """
#version 430 core
layout (location = 0) in vec3 aPos;
layout (location = 1) in vec3 aColor;

out vec3 vColor;

uniform float uTime;

void main() {
    // позиция уже в clip-space (генерируем сразу -1..1)
    float pulse = (0.5 + 0.5 * sin(uTime / 10));
    gl_Position = vec4(pow(aPos.x, pulse) * 2 - 1, aPos.y, aPos.z, 1.0);
    vColor = aColor;
}
""");

            // Фрагментный шейдер: берет цвет из атрибута + модифицирует по uniform времени
            Shader shaderF = new Shader(GL, Shader.ShaderType.Fragment, """
#version 430 core
in vec3 vColor;
out vec4 FragColor;

uniform float uTime;

void main() {
    // пульсация яркости по времени для дополнительной нагрузки
    float pulse = (0.5 + 0.5 * sin(uTime * 2.0));
    FragColor = vec4(vColor.r * pulse, vColor.g * (1-pulse), vColor.b * pulse, 1.0);
}
""");

            Program = new GLProgram(GL, shaderV, shaderF);
            Program.Bind();

            // генерация большого массива вершин: для каждого вертекса 6 float: x,y,z , r,g,b
            final int verts = TRIANGLES * 3;
            final int floatsPerVertex = 6;
            final int floatsTotal = verts * floatsPerVertex;

            // предупреждение о памяти
            long bytes = (long) floatsTotal * 4L;
            Logger.Info("Stress test: TRIANGLES=" + TRIANGLES + ", vertices=" + verts + ", floats=" + floatsTotal + ", bytes=" + bytes);

            FloatBuffer buf = WL.Byte.From(new float[floatsTotal]);

            // заполняем буфер случайными треугольниками в clip-space (-1..1)
            Random rnd = new Random(12345);
            for (int t = 0; t < TRIANGLES; t++) {
                // Генерируем треугольник близко друг к другу
                float cx = (rnd.nextFloat() * 2f - 1f); // центр -1..1
                float cy = (rnd.nextFloat() * 2f - 1f);
                float scale = 0.0025f + rnd.nextFloat() * 0.03f; // размер треугольника
                for (int v = 0; v < 3; v++) {
                    int idx = (t * 3 + v) * floatsPerVertex;
                    // простая форма треугольника вокруг центра
                    float angle = (float) (v * (2.0 * Math.PI / 3.0));
                    float x = cx + (float) Math.cos(angle) * scale;
                    float y = cy + (float) Math.sin(angle) * scale;
                    float z = 0.0f; // плоско в экранных координатах
                    buf.put(idx + 0, x);
                    buf.put(idx + 1, y);
                    buf.put(idx + 2, z);
                    // цвет - рандом маленький диапазон
                    buf.put(idx + 3, rnd.nextFloat() * 0.9f + 0.1f);
                    buf.put(idx + 4, rnd.nextFloat() * 0.9f + 0.1f);
                    buf.put(idx + 5, rnd.nextFloat() * 0.9f + 0.1f);
                }
            }

            // создаём VAO и VBO, один буфер для позиций+цветов
            VAO = new VertexConfig(GL);
            VAO.Bind();

            GLBuffer vbo = new GLBuffer(GL, GLBuffer.BufferType.Float);
            vbo.Bind();
            // используем явный размер (в байтах) и буфер
            vbo.Set(buf);

            // stride = 6 * 4 = 24 байта, offset для цвета = 3 * 4 = 12 байт
            int stride = floatsPerVertex * WLByte.ByteSize.Float.Size;
            long offsetPos = 0;
            long offsetColor = 3L * WLByte.ByteSize.Float.Size;

            // позиция -> location = 0, vec3
            VAO.Add(vbo, 0, VertexConfig.Count.Three, false, stride, offsetPos);
            // цвет -> location = 1, vec3
            VAO.Add(vbo, 1, VertexConfig.Count.Three, false, stride, offsetColor);

            // сбросим uniform стек и установим default для времени
            Program.ResetUniforms();
            Program.PushF(MyUniform.Time, 0f);

            // main loop
            long frame = 0;
            float FPS = -1;
            float FPST = 1000;
            float FPSS = -1;
            while (!W.ShouldClose()) {
                frame++;
                long FST = WL.System.Time.Nanosecond();

                Vec2I WindowSize = new Vec2I();
                W.SizeCopy(WindowSize);
                GL.Viewport(Vec2I.Zero, WindowSize);

                GL.Render.Clear(ColorF.Aqua);

                // обновляем uniform времени (секунды)
                float timeSec = (float) (frame / 60.0); // примерная замена, можно считать точнее
                Program.PushF(MyUniform.Time, timeSec);
                Program.UseUniforms();

                VAO.Draw(DrawMode.Triangle, verts);

                //WL.Thread.ClampFPS(120, FST);
                FPS = (int)WL.Thread.FPS(WL.Thread.DeltaTime(WL.System.Time.Nanosecond() - FST));
                FPST++;
                if(FPST > 300){
                    FPST = 0;
                    FPSS = FPS;
                }
                W.Title("Stress GOLUSand: triangles: " + TRIANGLES + " fps: " + FPSS + " | " + FPS);
                W.Tick();
                WL.GLFW.Tick();
            }

        } catch (Exception e) {
            Logger.Fatal("Произошла ошибка!", e);
        } finally {
            WL.GLFW.Stop();
            W = null;
        }
        WL.Logger.Stop();
    }
}
