#ifndef GLADIO_GL_COLOR_SWAP_H
#define GLADIO_GL_COLOR_SWAP_H

#include "gladio.h"
#include "gl_buffer.h"

typedef struct GLColorSwap {
    GLuint bufferId;
    GLuint program;
    int bufferSize;

    struct {
        int drawCount;
        int stride;
    } location;
} GLColorSwap;

extern GLColorSwap* GLColorSwap_create();
extern void GLColorSwap_run(GLColorSwap* colorSwap, GLBuffer* buffer, short bufStride, int bufOffset, int drawStart, int drawCount);
extern void GLColorSwap_destroy(GLColorSwap* colorSwap);

#endif
