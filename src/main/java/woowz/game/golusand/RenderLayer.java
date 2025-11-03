package woowz.game.golusand;

import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.object.enums.*;
import woowz.lib.object.gl.*;
import woowz.lib.object.massive.generated.MassiveByte;
import woowz.lib.object.massive.generated.MassiveFloat;

public class RenderLayer {
    public final String Name;
    public final TMRender RenderProperties;
    public final int W;
    public final int H;

    public enum RenderLayerUniform implements Uniform {
        Tiles ("Tiles" , UniformType.Texture),
        Color ("Color" , UniformType.Vec4F),
        Camera("Camera", UniformType.Vec3F);

        private final String Name;
        private final UniformType Type;
        RenderLayerUniform(String Name, UniformType Type){ this.Name = Name; this.Type = Type; }
        @Override public String Name() { return Name; }
        @Override public UniformType Type() { return Type; }
        @Override public Object Default() { return null; }
    }

    public RenderLayer(String Name, TMRender RenderProperties, int Width, int Height){
        try{
            this.Name = Name;
            this.RenderProperties = RenderProperties;
            this.W = Width; this.H = Height;

            Shader ShaderV = new Shader(Render.GL, ShaderType.Vertex, """
#version 430 core
layout (location = 0) in vec2 Pos;
out vec2 TexCoord;

uniform vec3 Camera;

void main() {
    gl_Position = vec4((Pos - Camera.xy) / Camera.z, 0, 1);
    TexCoord = Pos * 0.5 + 0.5;
}
""");
            Shader ShaderF = new Shader(Render.GL, ShaderType.Fragment, """
#version 430 core
out vec4 FragColor;
in vec2 TexCoord;

uniform sampler2D Tiles;
uniform vec4 Color;

void main() {
    bool HasTile = texture(Tiles, TexCoord).r == 1;
    if(!HasTile){ discard; }
    
    vec4 Result = Color;
    if(Result.a <= 0){ discard; }
    FragColor = Result;
}
""");
            Program = new Program(Render.GL, ShaderV, ShaderF);
            Program.Bind();
            Program.Push4F(RenderLayerUniform.Color, RenderProperties.Color);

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

            Program.PushT(RenderLayerUniform.Tiles, 0);
        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при создании рендер слоя [\"" + Name + "\", " + RenderProperties + ", " + Width + "x" + Height + "]!", e);
        }
    }

    public final Program      Program   ;
    public final VertexConfig VAO       ;
    public final Texture      TilesPlace;

    public void AddTile(int X, int Y){
        TilesPlace.Bind(0);
        TilesPlace.SetPixel(TilesPlace_1, X, Y);
    }
    private static final MassiveByte TilesPlace_1 = new MassiveByte((byte) 255, 1);

    public void RemoveTile(int X, int Y){
        TilesPlace.Bind(0);
        TilesPlace.SetPixel(TilesPlace_0, X, Y);
    }
    private static final MassiveByte TilesPlace_0 = new MassiveByte(1);

    public void Render(){
        Program.Bind();

        Program.Push3F(RenderLayerUniform.Camera,
                (Controller.Camera.X * 2 / W),
                (Controller.Camera.Y * 2 / H),
                Controller.Camera.Zoom
        );

        Program.UseUniforms();

        Program.Pop3F(RenderLayerUniform.Camera);

        TilesPlace.Bind(0);

        VAO.Bind();
        VAO.Draw(DrawMode.Triangle, 6);
    }

    @Override public String toString(){ return "RenderLayer(" + Name + ")"; }
}
