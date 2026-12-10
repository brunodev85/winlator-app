#ifndef GLADIO_GL_CONTEXT_H
#define GLADIO_GL_CONTEXT_H

#include "gladio.h"
#include "gl_renderer.h"
#include "gl_texture.h"

typedef struct GLXContext {
    EGLContext eglContext;
    GLRenderer renderer;
} GLXContext;

typedef struct GLContext {
    GLXContext* glxContext;
    int clientFd;
    RingBuffer* clientRing;
    RingBuffer* serverRing;
    JMethods jmethods;

    pthread_t requestHandlerThread;
    bool running;
    ArrayBuffer inputBuffer;
    ArrayBuffer outputBuffer;

    ThreadPool* threadPool;

    struct {
        GLuint renderbuffer;
        GLuint texture;
    } displayBufAttachment;

    GLuint savedDSATarget;
    GLuint savedDSAId;

    int currentWindowId;
    uint64_t lastPresentNs;
} GLContext;

extern GLContext* createGLContext(JNIEnv* env, jobject obj, int clientFd);
extern void destroyGLContext(JNIEnv* env, GLContext* context);
extern GLXContext* createGLXContext(int contextId, GLXContext* sharedContext);
extern void destroyGLXContext(GLXContext* glxContext);
extern void readCommandBuffer(GLContext* context);
extern void readVertexArrayElement(GLContext* context, int arrayIdx, int elementIdx);
extern void prepareVertexAttribsForDraw(GLContext* context, GLsizei drawCount, void** outIndices, GLenum indexType, GLint basevertex);
extern const char* getGLExtensions(int* numExtensions);
extern void presentIfFrontBufferBound(GLContext* context);

extern pthread_mutex_t glx_context_mutex;

#define GLX_CONTEXT_LOCK() pthread_mutex_lock(&glx_context_mutex)
#define GLX_CONTEXT_UNLOCK() pthread_mutex_unlock(&glx_context_mutex)

#define DRAW_ELEMENTS_WRAP(func) \
    ShaderConverter_updateBoundProgram(); \
    void* indices = NULL; \
    prepareVertexAttribsForDraw(context, count, &indices, type, 0); \
    func; \
    if (currentRenderer->clientState.needsPrepareVertexAttribsForDraw) \
        GLRenderer_disableUnusedVertexAttributes(currentRenderer)

#define DRAW_ELEMENTS_BASE_VERTEX_WRAP(func) \
    ShaderConverter_updateBoundProgram(); \
    void* indices = NULL; \
    prepareVertexAttribsForDraw(context, count, &indices, type, basevertex); \
    func; \
    if (currentRenderer->clientState.needsPrepareVertexAttribsForDraw) \
        GLRenderer_disableUnusedVertexAttributes(currentRenderer)

#define DRAW_ARRAYS_WRAP(func) \
    ShaderConverter_updateBoundProgram(); \
    prepareVertexAttribsForDraw(context, count, NULL, GL_NONE, first); \
    func; \
    if (currentRenderer->clientState.needsPrepareVertexAttribsForDraw) \
        GLRenderer_disableUnusedVertexAttributes(currentRenderer)

#endif