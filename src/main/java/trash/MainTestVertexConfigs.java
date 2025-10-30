package trash;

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
import java.util.ArrayList;
import java.util.List;

public class MainTestVertexConfigs {

    public enum MyUniform implements Uniform {
        Test("Test", UniformType.Vec4F),
        I   ("I"   , UniformType.Int);

        private final String Name;
        private final UniformType Type;
        MyUniform(String Name, UniformType Type){ this.Name = Name; this.Type = Type; }

        @Override public String Name() { return Name; }
        @Override public UniformType Type() { return Type; }
        @Override public Object Default() { return null; }
    }

    public static Window W;
    public static GL GL;

    public static List<VertexConfig> VAOs = new ArrayList<>();
    public static GLProgram Program;

    public static int TRIANGLE_COUNT = 1024;

    public static void Run(String[] Args){
        WL.Logger.Start();
        try {
            WL.GLFW.Start();

            W = new Window(new Window.Config());
            GL = new GL(W.Graphic);
            W.OnClose.Add((W_) -> {
                Logger.Info("Закрытие окна...");
                GL.Destroy(); GL = null;
            });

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
uniform int I;

// Генерация псевдослучайного числа на основе float seed
float rand(float seed) {
    return fract(sin(seed) * 43758.5453);
}

// Генерация уникального цвета на основе Test и I
vec3 uniqueColor(vec4 baseColor, int index) {
    // Используем компоненты Test и индекс для генерации нового "seed"
    float seedR = baseColor.r * 100.0 + float(index) * 1.0;
    float seedG = baseColor.g * 100.0 + float(index) * 2.0;
    float seedB = baseColor.b * 100.0 + float(index) * 3.0;

    // Получаем псевдослучайное смещение
    float r = clamp(baseColor.r + (rand(seedR) - 0.5), 0.0, 1.0);
    float g = clamp(baseColor.g + (rand(seedG) - 0.5), 0.0, 1.0);
    float b = clamp(baseColor.b + (rand(seedB) - 0.5), 0.0, 1.0);

    return vec3(r, g, b);
}

void main() {
    FragColor = vec4(uniqueColor(Test, I), Test.a);
}
""");

            Program = new GLProgram(GL, ShaderV, ShaderF);
            Program.Bind();

            // Сетка для треугольников
            int gridSize = (int) Math.ceil(Math.sqrt(TRIANGLE_COUNT));
            float step = 2.0f / gridSize; // шаг между центрами треугольников, чтобы умещались [-1,1]
            float halfStep = step / 2.0f;  // чтобы треугольник был в пределах ячейки

            float triSize = halfStep; // размер треугольника относительно ячейки

            for (int n = 0; n < TRIANGLE_COUNT; n++) {
                int col = n % gridSize;
                int row = n / gridSize;

                float centerX = -1.0f + col * step + halfStep;
                float centerY = -1.0f + row * step + halfStep;

                float s = triSize; // половина размера квадрата

                // 4 вершины квадрата: верхний левый, нижний левый, нижний правый, верхний правый
                float[] vertices = new float[]{
                        centerX - s, centerY + s, 0, // top-left
                        centerX - s, centerY - s, 0, // bottom-left
                        centerX + s, centerY - s, 0, // bottom-right

                        centerX - s, centerY + s, 0, // top-left (второй треугольник)
                        centerX + s, centerY - s, 0, // bottom-right
                        centerX + s, centerY + s, 0  // top-right
                };

                FloatBuffer Polygons = WL.Byte.From(vertices);

                GLBuffer VBO = new GLBuffer(GL, GLBuffer.BufferType.Float);
                VBO.Bind();
                VBO.Set(Polygons);

                VertexConfig VAO = new VertexConfig(GL);
                VAO.Bind();
                VAO.Add(VBO, 0, VertexConfig.Count.Three, false, 3 * WLByte.ByteSize.Float.Size, 0);

                VAOs.add(VAO);
            }

            while(!W.ShouldClose()){
                Tick();
            }

        } catch (Exception e) {
            Logger.Fatal("Произошла ошибка!", e);
        } finally {
            WL.GLFW.Stop();
            W = null;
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

        W.Title("GOLUSand " + TRIANGLE_COUNT + " VAOs: " + FPS);

        W.ShowGraphic();
    }

    private static int i = 0;
    public static void Render(){
        i++;

        GL.Viewport(Vec2I.Zero, WindowSize);

        GL.Render.Clear(ColorF.Black);

        Program.ResetUniforms();
        Program.Push4F(MyUniform.Test,
                (float) Math.abs(Math.sin((float) i / 100)),
                (float) Math.abs(Math.sin((float) i / 200)),
                (float) Math.abs(Math.sin((float) i / 300)),
                1);

        int i = 0;
        for (VertexConfig VAO : VAOs){
            VAO.Bind();
            Program.PushI(MyUniform.I, i++);
            Program.UseUniforms();
            VAO.Draw(DrawMode.Triangle, 6);
        }
    }
}
