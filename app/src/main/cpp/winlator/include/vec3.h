#ifndef VEC3_H
#define VEC3_H

#include "math.h"

static inline void vec3_apply_mat4(float vector[3], float matrix[16], float target[3]) {
    float x = vector[0], y = vector[1], z = vector[2];
    target[0] = matrix[0] * x + matrix[4] * y + matrix[8] * z + matrix[12];
    target[1] = matrix[1] * x + matrix[5] * y + matrix[9] * z + matrix[13];
    target[2] = matrix[2] * x + matrix[6] * y + matrix[10] * z + matrix[14];
}

static inline float vec3_dot(float a[3], float b[3]) {
    return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
}

static inline float vec3_length(float v[3]) {
    return sqrtf(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
}

static inline void vec3_normalize(float v[3]) {
    float invLength = 1.0f / vec3_length(v);

    if (!isfinite(invLength)) {
        v[0] = v[1] = v[2] = 0.0f;
        return;
    }

    v[0] *= invLength;
    v[1] *= invLength;
    v[2] *= invLength;
}

static inline void vec3_transform_direction(float vector[3], float matrix[16], float target[3]) {
    float x = vector[0], y = vector[1], z = vector[2];
    target[0] = matrix[0] * x + matrix[4] * y + matrix[8] * z;
    target[1] = matrix[1] * x + matrix[5] * y + matrix[9] * z;
    target[2] = matrix[2] * x + matrix[6] * y + matrix[10] * z;
    vec3_normalize(target);
}

#endif