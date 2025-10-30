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
    public final float TileSizeX;
    public final float TileSizeY;

    private final GL GL;
    private final VertexConfig VAO;
    private final GLBuffer VBO;
    private final GLProgram Program;

    public final TMaterial Material;

    public final int TileFloatSize = (6 * (3 + 4));

    public RenderLayer(TMaterial Material, int Width, int Height){
        try{
            this.GL = Render.GL;
            this.Material = Material;
            this.Width = Width; this.Height = Height;
            this.TileSizeX = 2f / Width ;
            this.TileSizeY = 2f / Height;

            V = new float[TileFloatSize];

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

    private final Map<Long, Integer> TileOffsets  = new HashMap<>();
    private final Map<Integer, Long> OffsetToHash = new HashMap<>();

    private long HashXY(int X, int Y){ return ((long) X << 32) | (Y & 0xFFFFFFFFL); }

    public void AddTile(int X, int Y, float R, float G, float B, float A){
        float SX = TileSizeX;
        float SY = TileSizeY;

        float PX = -1 + X * SX;
        float PY = -1 + Y * SY;

        float[] Tile = {
                PX     , PY     , 0, R, G, B, A,
                PX + SX, PY     , 0, R, G, B, A,
                PX + SX, PY + SY, 0, R, G, B, A,

                PX     , PY     , 0, R, G, B, A,
                PX + SX, PY + SY, 0, R, G, B, A,
                PX     , PY + SY, 0, R, G, B, A
        };

        Long    Hash   = HashXY(X, Y);
        Integer Offset = TileOffsets.remove(Hash);

        if(Offset != null){
            WL.Byte.Put(V, Tile, Offset);
        }else{
            ensureVCapacity(V_Count + TileFloatSize);
            WL.Byte.Put(V, Tile, V_Count);
            TileOffsets .put(Hash, V_Count);
            OffsetToHash.put(V_Count, Hash);
            V_Count += TileFloatSize;
        }

        V_Changed = true;
    }

    public void RemoveTile(int X, int Y){
        Long    Hash   = HashXY(X, Y);
        Integer Offset_ = TileOffsets.remove(Hash);
        if(Offset_ == null){ return; }

        int Offset = Offset_;
        OffsetToHash.remove(Offset);

        int LastTileOffset = V_Count - TileFloatSize;

        if(Offset != LastTileOffset && LastTileOffset >= 0){
            float[] Temp = new float[TileFloatSize];
            System.arraycopy(V, LastTileOffset, Temp, 0, TileFloatSize);
            WL.Byte.Put(V, Temp, Offset);
        }
    }

    public void RemoveAllTiles(){
        V_Count = 0;
        TileOffsets.clear();
        Arrays.fill(V, 0);
        V_Changed = true;
    }

    private void ensureVCapacity(int requiredBytes){
        if(V == null){
            int newSize = Math.max(1024, requiredBytes + 512);
            V = new byte[newSize];
            return;
        }
        if(requiredBytes <= V.length) return;

        // увеличиваем в 1.5-2 раза пока не покроем requiredBytes
        int newSize = V.length;
        while(newSize < requiredBytes){
            newSize = Math.max(newSize * 2, newSize + 1024);
        }
        byte[] newV = new byte[newSize];
        System.arraycopy(V, 0, newV, 0, V_Count); // копируем только реально занятые байты
        V = newV;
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
