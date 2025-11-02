package woowz.game.golusand;

import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.object.enums.*;
import woowz.lib.object.gl.*;
import woowz.lib.object.massive.generated.MassiveByte;
import woowz.lib.object.massive.generated.MassiveFloat;

public class RenderLayer {
    public final TMRender RenderProperties;
    public final int W;
    public final int H;

    public enum RenderLayerUniform implements Uniform {
        Tiles("Tiles", UniformType.Texture);

        private final String Name;
        private final UniformType Type;
        RenderLayerUniform(String Name, UniformType Type){ this.Name = Name; this.Type = Type; }
        @Override public String Name() { return Name; }
        @Override public UniformType Type() { return Type; }
        @Override public Object Default() { return null; }
    }

    public RenderLayer(TMRender RenderProperties, int Width, int Height){
        try{
            this.RenderProperties = RenderProperties;
            this.W = Width; this.H = Height;

            Shader ShaderV = new Shader(Render.GL, ShaderType.Vertex, """
#version 430 core
layout (location = 0) in vec2 Pos;
out vec2 TexCoord;

void main() {
    gl_Position = vec4(Pos, 0, 1);
    TexCoord = Pos * 0.5 + 0.5;
}
""");
            Shader ShaderF = new Shader(Render.GL, ShaderType.Fragment, """
#version 430 core
out vec4 FragColor;
uniform sampler2D Tiles;
in vec2 TexCoord;

void main() {
    bool HasTile = texture(Tiles, TexCoord).r == 1;
    FragColor = HasTile ? vec4(1,1,1,1) : vec4(0,0,0,1);
}
""");
            Program = new Program(Render.GL, ShaderV, ShaderF);

            MassiveFloat Squad = new MassiveFloat(new float[]{
                    -1, -1,
                     1, -1,
                     1,  1,

                     1,  1,
                    -1,  1,
                    -1, -1
            });

            Buffer VBO = new Buffer(Render.GL, BufferType.Float);
            VBO.Bind();
            VBO.Set(Squad);

            VAO = new VertexConfig(Render.GL);
            VAO.Bind();

            VAO.Add(VBO, 0, DataCount.Two, 2, 0);

            /* ======================================================== */

            TilesPlace = new Texture(Render.GL, TextureType.Plane);
            TilesPlace.Bind(0);

            TilesPlace.Filter(TextureFilter.Pixel);
            TilesPlace.Wrap(TextureWrap.Clamp);

            TilesPlace.Size(Width, Height);
            TilesPlace.PixelsType(Format.R_B);

            MassiveByte Pixels = new MassiveByte(Width * Height);

            TilesPlace.Set(Pixels);

        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при создании рендер слоя [" + RenderProperties + ", " + Width + "x" + Height + "]!", e);
        }
    }

    public final Program      Program   ;
    public final VertexConfig VAO       ;
    public final Texture      TilesPlace;

    public void AddTile(int X, int Y){
        TilesPlace.SetPixel(TilesPlace_1, X, Y);
    }
    private static final MassiveByte TilesPlace_1 = new MassiveByte((byte) 255, 1);

    public void RemoveTile(int X, int Y){
        TilesPlace.SetPixel(TilesPlace_0, X, Y);
    }
    private static final MassiveByte TilesPlace_0 = new MassiveByte(1);

    public void Render(){
        Program.Bind();

        TilesPlace.Bind(0);
        Program.PushT(RenderLayerUniform.Tiles, 0);

        Program.UseUniforms();
        VAO.Bind();
        VAO.Draw(DrawMode.Triangle, 6);
    }
}
