#include "stencil_two_side.h"

void StencilTwoSide_init(StencilTwoSide* stencilTwoSide) {
    stencilTwoSide->enabled = false;
    stencilTwoSide->activeFace = 0;

    stencilTwoSide->func[0].func = GL_ALWAYS;
    stencilTwoSide->func[0].ref = 0;
    stencilTwoSide->func[0].mask = ~0u;

    stencilTwoSide->func[1].func = GL_ALWAYS;
    stencilTwoSide->func[1].ref = 0;
    stencilTwoSide->func[1].mask = ~0u;

    stencilTwoSide->op[0].sfail = GL_KEEP;
    stencilTwoSide->op[0].dpfail = GL_KEEP;
    stencilTwoSide->op[0].dppass = GL_KEEP;

    stencilTwoSide->op[1].sfail = GL_KEEP;
    stencilTwoSide->op[1].dpfail = GL_KEEP;
    stencilTwoSide->op[1].dppass = GL_KEEP;

    stencilTwoSide->mask[0] = ~0u;
    stencilTwoSide->mask[1] = ~0u;
}

void StencilTwoSide_setActiveFace(StencilTwoSide* stencilTwoSide, GLenum face) {
    stencilTwoSide->activeFace = face - GL_FRONT;
}

void StencilTwoSide_setState(StencilTwoSide* stencilTwoSide, bool state) {
    stencilTwoSide->enabled = state;

    if (state) {
        glEnable(GL_STENCIL_TEST);
    }
    else glDisable(GL_STENCIL_TEST);

    if (state) {
        glStencilFuncSeparate(GL_FRONT, stencilTwoSide->func[0].func, stencilTwoSide->func[0].ref, stencilTwoSide->func[0].mask);
        glStencilOpSeparate(GL_FRONT, stencilTwoSide->op[0].sfail, stencilTwoSide->op[0].dpfail, stencilTwoSide->op[0].dppass);
        glStencilMaskSeparate(GL_FRONT, stencilTwoSide->mask[0]);

        glStencilFuncSeparate(GL_BACK, stencilTwoSide->func[1].func, stencilTwoSide->func[1].ref, stencilTwoSide->func[1].mask);
        glStencilOpSeparate(GL_BACK, stencilTwoSide->op[1].sfail, stencilTwoSide->op[1].dpfail, stencilTwoSide->op[1].dppass);
        glStencilMaskSeparate(GL_BACK, stencilTwoSide->mask[1]);
    }
    else {
        glStencilFunc(stencilTwoSide->func[0].func, stencilTwoSide->func[0].ref, stencilTwoSide->func[0].mask);
        glStencilOp(stencilTwoSide->op[0].sfail, stencilTwoSide->op[0].dpfail, stencilTwoSide->op[0].dppass);
        glStencilMask(stencilTwoSide->mask[0]);
    }
}

void StencilTwoSide_setFunc(StencilTwoSide* stencilTwoSide, GLenum func, GLint ref, GLuint mask) {
    uint8_t index = stencilTwoSide->activeFace;
    stencilTwoSide->func[index].func = func;
    stencilTwoSide->func[index].ref = ref;
    stencilTwoSide->func[index].mask = mask;

    if (stencilTwoSide->enabled) {
        glStencilFuncSeparate(GL_FRONT + stencilTwoSide->activeFace, func, ref, mask);
    }
    else glStencilFunc(func, ref, mask);
}

void StencilTwoSide_setMask(StencilTwoSide* stencilTwoSide, GLuint mask) {
    stencilTwoSide->mask[stencilTwoSide->activeFace] = mask;

    if (stencilTwoSide->enabled) {
        glStencilMaskSeparate(GL_FRONT + stencilTwoSide->activeFace, mask);
    }
    else glStencilMask(mask);
}

void StencilTwoSide_setOp(StencilTwoSide* stencilTwoSide, GLenum sfail, GLenum dpfail, GLenum dppass) {
    uint8_t index = stencilTwoSide->activeFace;
    stencilTwoSide->op[index].sfail = sfail;
    stencilTwoSide->op[index].dpfail = dpfail;
    stencilTwoSide->op[index].dppass = dppass;

    if (stencilTwoSide->enabled) {
        glStencilOpSeparate(GL_FRONT + stencilTwoSide->activeFace, sfail, dpfail, dppass);
    }
    else glStencilOp(sfail, dpfail, dppass);
}