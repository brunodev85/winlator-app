#ifndef GLADIO_GL_VAO_H
#define GLADIO_GL_VAO_H

#include "gladio.h"
#include "gl_buffer.h"

#define POSITION_ARRAY_INDEX 0
#define COLOR_ARRAY_INDEX 1
#define NORMAL_ARRAY_INDEX 2
#define TEXCOORD_ARRAY_INDEX 3
#define GENERIC_VERTEX_ARRAY_INDEX (TEXCOORD_ARRAY_INDEX + MAX_TEXTURES)

typedef struct GLVertexAttrib {
#ifdef GL_SERVER
    bool normalized;
    int type;
    int size;
#else
    int startOffset;
    int endOffset;
#endif
    GLBuffer* boundBuffer;
    void* pointer;
    short stride;
    bool enabled;
} GLVertexAttrib;

typedef struct GLVertexArrayObject {
    uint8_t maxEnabledAttribs;
    GLVertexAttrib attribs[VERTEX_ATTRIB_COUNT];
    GLBuffer* buffer[MAX_BUFFER_TARGETS];
} GLVertexArrayObject;

#define GL_SEND_VERTEX_ARRAY(requestCode, arrayIdx) \
    GL_CALL_LOCK(); \
    GLClientState* clientState = currentGLContext->clientState; \
    clientState->needsPrepareVertexAttribsForDraw = true; \
    GLuint index = arrayIdx == TEXCOORD_ARRAY_INDEX ? arrayIdx + clientState->activeTexCoord : arrayIdx; \
    GLBuffer* arrayBuffer = GLBuffer_getBound(GL_ARRAY_BUFFER); \
    GLVertexAttrib* vertexAttrib = &clientState->vao->attribs[index]; \
    vertexAttrib->boundBuffer = NULL; \
    vertexAttrib->stride = 0; \
    if (!arrayBuffer) { \
        vertexAttrib->stride = calculateVertexAttribStride(stride, size, type); \
        vertexAttrib->pointer = pointer; \
        pointer = (void*)0; \
    } \
    else { \
        if (arrayBuffer->mapped && arrayBuffer->persistent) { \
            vertexAttrib->boundBuffer = arrayBuffer; \
            vertexAttrib->stride = calculateVertexAttribStride(stride, size, type); \
            vertexAttrib->startOffset = (uint64_t)pointer; \
            vertexAttrib->endOffset = vertexAttrib->startOffset + MIN(4, size) * sizeofGLType(type); \
        } \
        vertexAttrib->pointer = NULL; \
    } \
    ArrayBuffer_rewind(&outputBuffer); \
    ArrayBuffer_put(&outputBuffer, size); \
    ArrayBuffer_putInt(&outputBuffer, type); \
    ArrayBuffer_putInt(&outputBuffer, stride); \
    ArrayBuffer_putInt(&outputBuffer, (uint64_t)pointer); \
    gl_send(currentGLContext->serverRing, requestCode, outputBuffer.buffer, outputBuffer.size); \
    GL_CALL_UNLOCK()

#define GL_READ_VERTEX_ARRAY(arrayIdx) \
    do { \
        GLbyte size = ArrayBuffer_get(&context->inputBuffer); \
        GLenum type = ArrayBuffer_getInt(&context->inputBuffer); \
        GLsizei stride = ArrayBuffer_getInt(&context->inputBuffer); \
        void* pointer = (void*)(uint64_t)ArrayBuffer_getInt(&context->inputBuffer); \
        GLClientState* clientState = &currentRenderer->clientState; \
        clientState->needsPrepareVertexAttribsForDraw = true; \
        GLBuffer* arrayBuffer = GLBuffer_getBound(GL_ARRAY_BUFFER); \
        GLVertexAttrib* vertexAttrib = &clientState->vao->attribs[arrayIdx]; \
        vertexAttrib->size = size; \
        vertexAttrib->type = type; \
        vertexAttrib->normalized = type != GL_FLOAT && type != GL_HALF_FLOAT && type != GL_DOUBLE; \
        vertexAttrib->stride = stride; \
        vertexAttrib->pointer = pointer; \
        vertexAttrib->boundBuffer = arrayBuffer; \
    } \
    while (0)

extern void GLVertexArrayObject_setAttribState(GLClientState* clientState, GLuint index, bool enabled);
extern void GLVertexArrayObject_setBound(GLClientState* clientState, GLuint id);
extern void GLVertexArrayObject_delete(GLClientState* clientState, GLuint id);

#ifdef GL_SERVER
extern int GLVertexArrayObject_getLocation(GLClientState* clientState, int index);
#endif

static inline short calculateVertexAttribStride(short stride, int size, GLenum type) {
    return stride > 0 ? stride : MIN(4, size) * sizeofGLType(type);
}

#endif