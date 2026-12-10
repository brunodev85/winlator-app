#ifndef WINLATOR_COLOR_UTILS_H
#define WINLATOR_COLOR_UTILS_H

#include <stdint.h>

static inline uint16_t pack_RGBA8_to_A1RGB5(uint8_t r, uint8_t g, uint8_t b, uint8_t a) {
    uint16_t r5 = (r >> 3) & 0x1f;
    uint16_t g5 = (g >> 3) & 0x1f;
    uint16_t b5 = (b >> 3) & 0x1f;
    uint16_t a1 = (a >> 7) & 0x01;
    return (a1 << 15) | (b5 << 10) | (g5 << 5) | r5;
}

static inline uint16_t pack_RGB8_to_RGB565(uint8_t r, uint8_t g, uint8_t b) {
    uint16_t r5 = (r & 0xf8) << 8;
    uint16_t g6 = (g & 0xfc) << 3;
    uint16_t b5 = (b >> 3);
    return r5 | g6 | b5;
}

static inline uint16_t swizzle_A1RGB5_to_RGB5A1(uint16_t pixel) {
    uint16_t r =  pixel & 0x1f;
    uint16_t g = (pixel >> 5) & 0x1f;
    uint16_t b = (pixel >> 10) & 0x1f;
    uint16_t a = (pixel >> 15) & 0x01;
    return (a & 0x01) | ((r & 0x1f) << 1) | ((g & 0x1f) << 6) | ((b & 0x1f) << 11);
}

static inline uint16_t swizzle_ARGB4_to_RGBA4(uint16_t pixel) {
    GLushort r = pixel & 0x0f;
    GLushort g = (pixel >> 4) & 0x0f;
    GLushort b = (pixel >> 8) & 0x0f;
    GLushort a = (pixel >> 12) & 0x0f;
    return ((b & 0x0f) << 12) | ((g & 0x0f) << 8) | ((r & 0x0f) << 4) | (a & 0x0f);
}

#endif