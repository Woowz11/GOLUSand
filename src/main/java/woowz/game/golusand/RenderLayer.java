package woowz.game.golusand;

import woowz.game.golusand.tile.info.TMRender;
import woowz.lib.object.enums.BufferType;
import woowz.lib.object.enums.DataCount;
import woowz.lib.object.enums.DrawMode;
import woowz.lib.object.enums.ShaderType;
import woowz.lib.object.gl.Buffer;
import woowz.lib.object.gl.Program;
import woowz.lib.object.gl.Shader;
import woowz.lib.object.gl.VertexConfig;
import woowz.lib.object.massive.generated.MassiveFloat;

public class RenderLayer {
    public final TMRender RenderProperties;
    public final int W;
    public final int H;

    public RenderLayer(TMRender RenderProperties, int Width, int Height){
        try{
            this.RenderProperties = RenderProperties;
            this.W = Width; this.H = Height;

            Shader ShaderV = new Shader(Render.GL, ShaderType.Vertex, """
#version 430 core
layout (location = 0) in vec2 Pos;

void main() {
    gl_Position = vec4(Pos, 0, 1);
}
""");
            Shader ShaderF = new Shader(Render.GL, ShaderType.Fragment, """
#version 430 core
out vec4 FragColor;

void main() {
    FragColor = vec4(1, 0, 0, 1);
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

        } catch (Exception e) {
            throw new GOLUSException("Произошла ошибка при создании рендер слоя [" + RenderProperties + ", " + Width + "x" + Height + "]!", e);
        }
    }

    public final Program      Program;
    public final VertexConfig VAO    ;

    public void Render(){
        Program.Bind();
        VAO.Bind();
        VAO.Draw(DrawMode.Triangle, 6);
    }
}
