#ifndef GLADIO_GL_VAO_H
#define GLADIO_GL_VAO_H

#include "gladio.h"
#include "gl_buffer.h"

#define POSITION_ARRAY_INDEX 0
#define COLOR_ARRAY_INDEX 1
#define NORMAL_ARRAY_INDEX 2
#define TEXCOORD_ARRAY_INDEX 3
#define GENERIC_VERTEX_ARRAY_INDEX (TEXCOORD_ARRAY_INDEX + MAX_TEXTURES)

#define GL_GENERIC_VERTEX_ARRAY 0x9500

#define VERTEX_ATTRIB_DISABLED 0
#define VERTEX_ATTRIB_LEGACY_ENABLED 1
#define VERTEX_ATTRIB_ENABLED 2

typedef struct GLVertexAttrib {
#ifdef GL_SERVER
    bool normalized;
    int type;
    GLuint boundArrayBuffer;
#endif
    int size;
    void* pointer;
    short stride;
    uint8_t state;
} GLVertexAttrib;

typedef struct GLVertexArrayObject {
    uint8_t maxEnabledAttribs;
    GLVertexAttrib attribs[VERTEX_ATTRIB_COUNT];
    GLBuffer* buffer[MAX_BUFFER_TARGETS];
    GLuint bgraBuffer;
} GLVertexArrayObject;

#define GL_SEND_VERTEX_ARRAY(requestCode, arrayIdx) \
    GL_CALL_LOCK(); \
    GLClientState* clientState = currentGLContext->clientState; \
    GLuint index = arrayIdx == TEXCOORD_ARRAY_INDEX ? arrayIdx + clientState->activeTexCoord : arrayIdx; \
    GLBuffer* arrayBuffer = GLBuffer_getBound(GL_ARRAY_BUFFER); \
    if (arrayBuffer) { \
        if (clientState->program || clientState->usingARBProgram) { \
            GLVertexArrayObject_setAttribState(clientState, index, VERTEX_ATTRIB_DISABLED, true); \
            GLboolean normalized = type != GL_FLOAT && type != GL_HALF_FLOAT ? GL_TRUE : GL_FALSE; \
            glVertexAttribPointer(INT32_MAX + index, size, type, normalized, stride, pointer); \
            goto unlock; \
        } \
        pointer = arrayBuffer->mappedData + (uint64_t)pointer; \
    } \
    GLVertexArrayObject_setAttribState(clientState, index, VERTEX_ATTRIB_LEGACY_ENABLED, false); \
    GLVertexAttrib* vertexAttrib = &clientState->vao->attribs[index]; \
    vertexAttrib->size = size * sizeofGLType(type); \
    vertexAttrib->stride = stride > 0 ? stride : vertexAttrib->size; \
    vertexAttrib->pointer = pointer; \
    ArrayBuffer_rewind(&outputBuffer); \
    ArrayBuffer_put(&outputBuffer, size); \
    ArrayBuffer_putInt(&outputBuffer, type); \
    ArrayBuffer_putInt(&outputBuffer, stride); \
    gl_send(currentGLContext->serverRing, requestCode, outputBuffer.buffer, outputBuffer.size); \
    unlock: \
    GL_CALL_UNLOCK()

#define GL_READ_VERTEX_ARRAY(arrayIdx) \
    do { \
        GLbyte size = ArrayBuffer_get(&context->inputBuffer); \
        GLenum type = ArrayBuffer_getInt(&context->inputBuffer); \
        GLsizei stride = ArrayBuffer_getInt(&context->inputBuffer); \
        GLClientState* clientState = &currentRenderer->clientState; \
        bool hasBoundProgram = clientState->program || ARBProgram_isActive(GL_VERTEX_PROGRAM_ARB); \
        GLVertexArrayObject_setAttribState(clientState, arrayIdx, VERTEX_ATTRIB_LEGACY_ENABLED, false); \
        GLVertexAttrib* vertexAttrib = &clientState->vao->attribs[arrayIdx]; \
        vertexAttrib->size = size; \
        vertexAttrib->type = type; \
        vertexAttrib->normalized = type != GL_FLOAT && type != GL_HALF_FLOAT && hasBoundProgram; \
        vertexAttrib->stride = stride > 0 || hasBoundProgram ? stride : (size * sizeofGLType(type)); \
        vertexAttrib->pointer = NULL; \
    } \
    while (0)

extern void GLVertexArrayObject_setAttribState(GLClientState* clientState, GLuint index, uint8_t state, bool clear);
extern void GLVertexArrayObject_setBound(GLClientState* clientState, GLuint id);
extern void GLVertexArrayObject_delete(GLClientState* clientState, GLuint id);

#endif