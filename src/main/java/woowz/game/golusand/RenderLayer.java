package woowz.game.golusand;

import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.WL;
import woowz.lib.object.enums.*;
import woowz.lib.object.gl.*;
import woowz.lib.object.massive.generated.MassiveByte;
import woowz.lib.object.massive.generated.MassiveFloat;

public class RenderLayer {
    public final TMRender RenderProperties;
    public final int W;
    public final int H;

    public enum MyUniform implements Uniform {
        Test("Test", UniformType.Texture);

        private final String Name;
        private final UniformType Type;
        MyUniform(String Name, UniformType Type){ this.Name = Name; this.Type = Type; }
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
uniform sampler2D Test;
in vec2 TexCoord;

void main() {
    FragColor = texture(Test, TexCoord);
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

            //-----------

            Texture TestTexture = new Texture(Render.GL, TextureType.Plane);
            TestTexture.Bind(0);

            TestTexture.Filter(TextureFilter.Pixel);
            TestTexture.Wrap(TextureWrap.Tiles);

            TestTexture.Size(3, 3);
            TestTexture.PixelsType(Format.RGBA_B);

            byte I = (byte)255;

            MassiveByte Pixels = new MassiveByte(new byte[]{
                    I,0,0,I,   0,I,0,I,   0,0,I,I,
                    I,I,0,I,   0,I,I,I,   I,0,I,I,
                    I,I,I,I,   I,I,I,I,   I,I,I,I,
            });
            WL.Byte.Flip(Pixels, 3, 3, 4, false, true);

            TestTexture.Set(Pixels);

        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при создании рендер слоя [" + RenderProperties + ", " + Width + "x" + Height + "]!", e);
        }
    }

    public final Program      Program;
    public final VertexConfig VAO    ;

    public void Render(){
        Program.Bind();
        Program.ResetUniforms();

        Program.PushT(MyUniform.Test, 0);

        Program.UseUniforms();
        VAO.Bind();
        VAO.Draw(DrawMode.Triangle, 6);
    }
}
