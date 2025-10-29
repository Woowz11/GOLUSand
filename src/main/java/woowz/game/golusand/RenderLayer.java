package woowz.game.golusand;

import woowz.lib.WL;
import woowz.lib.action.WLByte;
import woowz.lib.object.GL;
import woowz.lib.object.GLProgram;
import woowz.lib.object.Shader;
import woowz.lib.object.buffer.GLBuffer;
import woowz.lib.object.buffer.VertexConfig;
import woowz.lib.object.enums.DrawMode;

public class RenderLayer {
    public final int Width;
    public final int Height;
    public final float TileSize;

    private final GL GL;
    private final VertexConfig VAO;
    private final GLBuffer VBO;
    private final GLProgram Program;

    public final String Name;

    public RenderLayer(String Name, int Width, int Height){
        try{
            this.GL = Render.GL;
            this.Name = Name;
            this.Width = Width; this.Height = Height;
            this.TileSize = 2f / Math.max(Width, Height);

            V = new float[Width * Height * (6 * (3 + 4))];

            Shader ShaderV = new Shader(GL, Shader.ShaderType.Vertex, """
#version 430 core
layout (location = 0) in vec3 aPos;
layout (location = 1) in vec4 aColor;
out vec4 vColor;
void main() {
    vColor = aColor;
    gl_Position = vec4(aPos, 1.0);
}
""");

            Shader ShaderF = new Shader(GL, Shader.ShaderType.Fragment, """
#version 430 core
in vec4 vColor;
out vec4 FragColor;
void main() {
    FragColor = vColor;
}
""");

            this.Program = new GLProgram(GL, ShaderV, ShaderF);
            Program.Bind();

            this.VAO = new VertexConfig(GL);
            VAO.Bind();

            this.VBO = new GLBuffer(GL, GLBuffer.BufferType.Float);
            VBO.Bind();
            VBO.Set(WL.Byte.From(V));

            VAO.Add(VBO, 0, VertexConfig.Count.Three, false, 7 * WLByte.ByteSize.Float.Size, 0);
            VAO.Add(VBO, 1, VertexConfig.Count.Four , false, 7 * WLByte.ByteSize.Float.Size, 3L * WLByte.ByteSize.Float.Size);
        } catch (Exception e) {
            throw new GOLUSandException("Произошла ошибка при создании рендер слоя [" + Name + ", " + Width + "x" + Height + "]!", e);
        }
    }

    private final float[] V;
    private int V_Count = 0;

    public void UpdateBuffer(){
        VBO.Bind();
        VBO.Set(WL.Byte.From(V));
    }

    public void AddTile(int X, int Y, float R, float G, float B, float A){
        float S = TileSize;

        float PX = -1 + X * S;
        float PY = -1 + Y * S;

        float[] Tile = {
                PX    , PY    , 0, R, G, B, A,
                PX + S, PY    , 0, R, G, B, A,
                PX + S, PY + S, 0, R, G, B, A,

                PX    , PY    , 0, R, G, B, A,
                PX + S, PY + S, 0, R, G, B, A,
                PX    , PY + S, 0, R, G, B, A
        };

        WL.Byte.Put(V, Tile, V_Count);
        V_Count += Tile.length;
    }

    public void Render(){
        Program.Bind();
        VAO.Bind();
        VAO.Draw(DrawMode.Triangle, V_Count / 7);
    }
}
