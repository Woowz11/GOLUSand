package woowz.game.golusand;

import woowz.game.golusand.tile.info.TMaterial;
import woowz.lib.WL;
import woowz.lib.action.WLByte;
import woowz.lib.object.GL;
import woowz.lib.object.GLProgram;
import woowz.lib.object.Shader;
import woowz.lib.object.buffer.GLBuffer;
import woowz.lib.object.buffer.VertexConfig;
import woowz.lib.object.enums.DrawMode;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class RenderLayer {
    public final int Width;
    public final int Height;
    public final float TileSize;

    private final GL GL;
    private final VertexConfig VAO;
    private final GLBuffer VBO;
    private final GLProgram Program;

    public final TMaterial Material;

    public final int TileByteSize = (6 * (3 + 4));

    public RenderLayer(TMaterial Material, int Width, int Height){
        try{
            this.GL = Render.GL;
            this.Material = Material;
            this.Width = Width; this.Height = Height;
            this.TileSize = 2f / Math.max(Width, Height);

            V = new float[Width * Height * TileByteSize];
            TileOffsets = new HashMap<>();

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
            VBO.Usage(GLBuffer.BufferUsage.Sometimes);
            VBO.Set(WL.Byte.From(V));

            VAO.Add(VBO, 0, VertexConfig.Count.Three, false, 7 * WLByte.ByteSize.Float.Size, 0);
            VAO.Add(VBO, 1, VertexConfig.Count.Four , false, 7 * WLByte.ByteSize.Float.Size, 3L * WLByte.ByteSize.Float.Size);
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при создании рендер слоя [" + Material + ", " + Width + "x" + Height + "]!", e);
        }
    }

    private final float[] V;
    private int V_Count = 0;

    private final Map<Long, Integer> TileOffsets;

    private long HashXY(int X, int Y){ return ((long) X << 32) | (Y & 0xFFFFFFFFL); }

    public void AddTile(int X, int Y, float R, float G, float B, float A){
        float S = TileSize;

        float PX = -1 + X * S;
        float PY = -1 + Y * S;

        RemoveTile(X, Y);

        float[] Tile = {
                PX    , PY    , 0, R, G, B, A,
                PX + S, PY    , 0, R, G, B, A,
                PX + S, PY + S, 0, R, G, B, A,

                PX    , PY    , 0, R, G, B, A,
                PX + S, PY + S, 0, R, G, B, A,
                PX    , PY + S, 0, R, G, B, A
        };

        WL.Byte.Put(V, Tile, V_Count);
        TileOffsets.put(HashXY(X, Y), V_Count);
        V_Count += Tile.length;

        V_Changed = true;
    }

    public void RemoveTile(int X, int Y){
        Long Hash = HashXY(X, Y);
        Integer Offset = TileOffsets.remove(Hash);
        if(Offset == null){ return; }

        for(int i = 0; i < TileByteSize; i++){
            V[Offset + i] = 0;
        }

        V_Changed = true;
    }

    public void RemoveAllTiles(){
        V_Count = 0;
        TileOffsets.clear();
        Arrays.fill(V, 0);
        V_Changed = true;
    }

    private boolean V_Changed = false;
    public void Render(){
        if(V_Count == 0){ return; }

        Program.Bind();
        VAO.Bind();
        if(V_Changed) {
            VBO.Bind();
            VBO.Set(WL.Byte.From(V));
            V_Changed = false;
        }
        VAO.Draw(DrawMode.Triangle, V_Count / 7);
    }
}
