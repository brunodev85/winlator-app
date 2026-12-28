#ifndef GLADIO_STENCIL_TWO_SIDE_H
#define GLADIO_STENCIL_TWO_SIDE_H

#include "gladio.h"

typedef struct StencilTwoSide {
    bool enabled;
    uint8_t activeFace;

    struct {
        GLenum func;
        GLint ref;
        GLuint mask;
    } func[2];

    struct {
        GLenum sfail;
        GLenum dpfail;
        GLenum dppass;
    } op[2];

    GLuint mask[2];
} StencilTwoSide;

extern void StencilTwoSide_init(StencilTwoSide* stencilTwoSide);
extern void StencilTwoSide_setActiveFace(StencilTwoSide* stencilTwoSide, GLenum face);
extern void StencilTwoSide_setState(StencilTwoSide* stencilTwoSide, bool state);
extern void StencilTwoSide_setFunc(StencilTwoSide* stencilTwoSide, GLenum func, GLint ref, GLuint mask);
extern void StencilTwoSide_setMask(StencilTwoSide* stencilTwoSide, GLuint mask);
extern void StencilTwoSide_setOp(StencilTwoSide* stencilTwoSide, GLenum sfail, GLenum dpfail, GLenum dppass);

#endif
