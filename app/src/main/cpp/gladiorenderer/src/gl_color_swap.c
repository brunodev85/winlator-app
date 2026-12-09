#include "gl_color_swap.h"
#include "gl_context.h"
#include "gl_buffer.h"

#define COLOR_SWAP_COMPUTE_SHADER \
    "#version 310 es\n" \
    "layout(local_size_x = 64, local_size_y = 1, local_size_z = 1) in;\n" \
\
    "layout(std430, binding = 0) readonly buffer InputBuffer {\n" \
        "uint inPixels[];\n" \
    "};\n" \
\
    "layout(std430, binding = 1) writeonly buffer OutputBuffer {\n" \
        "uint outPixels[];\n" \
    "};\n" \
\
    "uniform int drawCount;\n" \
    "uniform int stride;\n" \
\
    "void main() {\n" \
        "int idx = int(gl_GlobalInvocationID.x);\n" \
        "if (idx >= drawCount) return;\n" \
        "vec4 color = unpackUnorm4x8(inPixels[idx*stride]);\n" \
        "outPixels[idx*stride] = packUnorm4x8(color.bgra);\n" \
    "}\n"

GLColorSwap* GLColorSwap_create() {
    GLColorSwap* colorSwap = calloc(1, sizeof(GLColorSwap));
    glGenBuffers(1, &colorSwap->bufferId);

    const char* computeShader = COLOR_SWAP_COMPUTE_SHADER;
    GLuint computeShaderId = glCreateShader(GL_COMPUTE_SHADER);
    glShaderSource(computeShaderId, 1, &computeShader, NULL);
    glCompileShader(computeShaderId);

    GLint success;
    glGetShaderiv(computeShaderId, GL_COMPILE_STATUS, &success);
    if (!success) {
        GLchar infoLog[512];
        glGetShaderInfoLog(computeShaderId, 512, NULL, infoLog);
        println("gladio: could not compile compute shader\n%s\n", infoLog);
        exit(1);
    }

    colorSwap->program = glCreateProgram();
    glAttachShader(colorSwap->program, computeShaderId);
    glLinkProgram(colorSwap->program);

    glGetProgramiv(colorSwap->program, GL_LINK_STATUS, &success);
    if (!success) {
        GLchar infoLog[512];
        glGetProgramInfoLog(colorSwap->program, 512, NULL, infoLog);
        println("gladio: could not link program %d\n%s\n", colorSwap->program, infoLog);
        exit(1);
    }

    glDeleteShader(computeShaderId);

    colorSwap->location.drawCount = glGetUniformLocation(colorSwap->program, "drawCount");
    colorSwap->location.stride = glGetUniformLocation(colorSwap->program, "stride");
    return colorSwap;
}

void GLColorSwap_run(GLColorSwap* colorSwap, GLuint bufferId, short bufStride, int bufOffset, int drawStart, int drawCount) {
    if (bufStride == 0) bufStride = sizeof(int);
    int bufferSize = GLBuffer_getSize(bufferId);
    if (bufferSize == 0) return;

    glBindBuffer(GL_ARRAY_BUFFER, colorSwap->bufferId);
    if (bufferSize != colorSwap->bufferSize) {
        glBufferData(GL_ARRAY_BUFFER, bufferSize, NULL, GL_DYNAMIC_DRAW);
        colorSwap->bufferSize = bufferSize;
    }

    int offset = drawStart * bufStride + bufOffset;
    glBindBufferRange(GL_SHADER_STORAGE_BUFFER, 0, bufferId, offset, drawCount * bufStride);
    glBindBufferRange(GL_SHADER_STORAGE_BUFFER, 1, colorSwap->bufferId, offset, drawCount * bufStride);

    glUseProgram(colorSwap->program);
    glUniform1i(colorSwap->location.drawCount, drawCount);
    glUniform1i(colorSwap->location.stride, bufStride / sizeof(int));

    const GLuint localSizeX = 64;
    GLuint numGroupsX = (drawCount + localSizeX - 1) / localSizeX;

    glDispatchCompute(numGroupsX, 1, 1);
    glMemoryBarrier(GL_VERTEX_ATTRIB_ARRAY_BARRIER_BIT);

    glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 0, 0);
    glBindBufferBase(GL_SHADER_STORAGE_BUFFER, 1, 0);

    if (currentRenderer->clientState.program) {
        glUseProgram(currentRenderer->clientState.program->id);
    }
}

void GLColorSwap_destroy(GLColorSwap* colorSwap) {
    if (!colorSwap) return;
    glDeleteBuffers(1, &colorSwap->bufferId);
    glDeleteProgram(colorSwap->program);
    free(colorSwap);
}
