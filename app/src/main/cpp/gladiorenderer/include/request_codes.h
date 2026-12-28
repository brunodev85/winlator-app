#ifndef GLADIO_REQUEST_CODES_H
#define GLADIO_REQUEST_CODES_H

#define REQUEST_CODE_SET_CURRENT_RENDER_WINDOW 1
#define REQUEST_CODE_SWAP_DISPLAY_BUFFERS 2

#define REQUEST_CODE_GL_DSA_START 10
#define REQUEST_CODE_GL_DSA_SAVE_ACTIVE_TEXTURE 10
#define REQUEST_CODE_GL_DSA_RESTORE_ACTIVE_TEXTURE 11
#define REQUEST_CODE_GL_DSA_SAVE_BOUND_TEXTURE 12
#define REQUEST_CODE_GL_DSA_RESTORE_BOUND_TEXTURE 13
#define REQUEST_CODE_GL_DSA_SAVE_BOUND_BUFFER 14
#define REQUEST_CODE_GL_DSA_RESTORE_BOUND_BUFFER 15
#define REQUEST_CODE_GL_DSA_SAVE_BOUND_ARB_PROGRAM 16
#define REQUEST_CODE_GL_DSA_RESTORE_BOUND_ARB_PROGRAM 17
#define REQUEST_CODE_GL_DSA_SAVE_BOUND_FRAMEBUFFER 18
#define REQUEST_CODE_GL_DSA_RESTORE_BOUND_FRAMEBUFFER 19
#define REQUEST_CODE_GL_DSA_SAVE_BOUND_RENDERBUFFER 20
#define REQUEST_CODE_GL_DSA_RESTORE_BOUND_RENDERBUFFER 21

#define REQUEST_CODE_GL_CALL_START 100
#define REQUEST_CODE_GL_CALL_COUNT 423

#define REQUEST_CODE_GL_ACCUM 100
#define REQUEST_CODE_GL_ACTIVE_STENCIL_FACE_EXT 101
#define REQUEST_CODE_GL_ACTIVE_TEXTURE 102
#define REQUEST_CODE_GL_ALPHA_FUNC 103
#define REQUEST_CODE_GL_ARRAY_ELEMENT 104
#define REQUEST_CODE_GL_ATTACH_SHADER 105
#define REQUEST_CODE_GL_BEGIN 106
#define REQUEST_CODE_GL_BEGIN_CONDITIONAL_RENDER 107
#define REQUEST_CODE_GL_BEGIN_QUERY 108
#define REQUEST_CODE_GL_BEGIN_TRANSFORM_FEEDBACK 109
#define REQUEST_CODE_GL_BIND_ATTRIB_LOCATION 110
#define REQUEST_CODE_GL_BIND_BUFFER 111
#define REQUEST_CODE_GL_BIND_BUFFER_BASE 112
#define REQUEST_CODE_GL_BIND_BUFFER_RANGE 113
#define REQUEST_CODE_GL_BIND_FRAG_DATA_LOCATION 114
#define REQUEST_CODE_GL_BIND_FRAG_DATA_LOCATION_INDEXED 115
#define REQUEST_CODE_GL_BIND_FRAMEBUFFER 116
#define REQUEST_CODE_GL_BIND_PROGRAM_ARB 117
#define REQUEST_CODE_GL_BIND_RENDERBUFFER 118
#define REQUEST_CODE_GL_BIND_SAMPLER 119
#define REQUEST_CODE_GL_BIND_TEXTURE 120
#define REQUEST_CODE_GL_BIND_VERTEX_ARRAY 121
#define REQUEST_CODE_GL_BITMAP 122
#define REQUEST_CODE_GL_BLEND_COLOR 123
#define REQUEST_CODE_GL_BLEND_EQUATION 124
#define REQUEST_CODE_GL_BLEND_EQUATION_SEPARATE 125
#define REQUEST_CODE_GL_BLEND_EQUATION_SEPARATEI 126
#define REQUEST_CODE_GL_BLEND_EQUATIONI 127
#define REQUEST_CODE_GL_BLEND_FUNC 128
#define REQUEST_CODE_GL_BLEND_FUNC_SEPARATE 129
#define REQUEST_CODE_GL_BLEND_FUNC_SEPARATEI 130
#define REQUEST_CODE_GL_BLEND_FUNCI 131
#define REQUEST_CODE_GL_BLIT_FRAMEBUFFER 132
#define REQUEST_CODE_GL_BUFFER_DATA 133
#define REQUEST_CODE_GL_BUFFER_STORAGE 134
#define REQUEST_CODE_GL_BUFFER_SUB_DATA 135
#define REQUEST_CODE_GL_CALL_LIST 136
#define REQUEST_CODE_GL_CALL_LISTS 137
#define REQUEST_CODE_GL_CHECK_FRAMEBUFFER_STATUS 138
#define REQUEST_CODE_GL_CLAMP_COLOR 139
#define REQUEST_CODE_GL_CLEAR 140
#define REQUEST_CODE_GL_CLEAR_ACCUM 141
#define REQUEST_CODE_GL_CLEAR_BUFFERFI 142
#define REQUEST_CODE_GL_CLEAR_BUFFERFV 143
#define REQUEST_CODE_GL_CLEAR_BUFFERIV 144
#define REQUEST_CODE_GL_CLEAR_BUFFERUIV 145
#define REQUEST_CODE_GL_CLEAR_COLOR 146
#define REQUEST_CODE_GL_CLEAR_DEPTHF 147
#define REQUEST_CODE_GL_CLEAR_INDEX 148
#define REQUEST_CODE_GL_CLEAR_STENCIL 149
#define REQUEST_CODE_GL_CLIENT_ACTIVE_TEXTURE 150
#define REQUEST_CODE_GL_CLIENT_WAIT_SYNC 151
#define REQUEST_CODE_GL_CLIP_PLANE 152
#define REQUEST_CODE_GL_COLOR4F 153
#define REQUEST_CODE_GL_COLOR_MASK 154
#define REQUEST_CODE_GL_COLOR_MASKI 155
#define REQUEST_CODE_GL_COLOR_MATERIAL 156
#define REQUEST_CODE_GL_COLOR_POINTER 157
#define REQUEST_CODE_GL_COMPILE_SHADER 158
#define REQUEST_CODE_GL_COMPRESSED_TEX_IMAGE2D 159
#define REQUEST_CODE_GL_COMPRESSED_TEX_SUB_IMAGE2D 160
#define REQUEST_CODE_GL_COPY_BUFFER_SUB_DATA 161
#define REQUEST_CODE_GL_COPY_PIXELS 162
#define REQUEST_CODE_GL_COPY_TEX_IMAGE2D 163
#define REQUEST_CODE_GL_COPY_TEX_SUB_IMAGE2D 164
#define REQUEST_CODE_GL_COPY_TEX_SUB_IMAGE3D 165
#define REQUEST_CODE_GL_CREATE_PROGRAM 166
#define REQUEST_CODE_GL_CREATE_SHADER 167
#define REQUEST_CODE_GL_CULL_FACE 168
#define REQUEST_CODE_GL_DELETE_BUFFERS 169
#define REQUEST_CODE_GL_DELETE_FRAMEBUFFERS 170
#define REQUEST_CODE_GL_DELETE_LISTS 171
#define REQUEST_CODE_GL_DELETE_OBJECT_ARB 172
#define REQUEST_CODE_GL_DELETE_PROGRAM 173
#define REQUEST_CODE_GL_DELETE_PROGRAMS_ARB 174
#define REQUEST_CODE_GL_DELETE_QUERIES 175
#define REQUEST_CODE_GL_DELETE_RENDERBUFFERS 176
#define REQUEST_CODE_GL_DELETE_SAMPLERS 177
#define REQUEST_CODE_GL_DELETE_SHADER 178
#define REQUEST_CODE_GL_DELETE_SYNC 179
#define REQUEST_CODE_GL_DELETE_TEXTURES 180
#define REQUEST_CODE_GL_DELETE_VERTEX_ARRAYS 181
#define REQUEST_CODE_GL_DEPTH_FUNC 182
#define REQUEST_CODE_GL_DEPTH_MASK 183
#define REQUEST_CODE_GL_DEPTH_RANGEF 184
#define REQUEST_CODE_GL_DETACH_SHADER 185
#define REQUEST_CODE_GL_DISABLE 186
#define REQUEST_CODE_GL_DISABLE_CLIENT_STATE 187
#define REQUEST_CODE_GL_DISABLE_VERTEX_ATTRIB_ARRAY 188
#define REQUEST_CODE_GL_DISABLEI 189
#define REQUEST_CODE_GL_DISPATCH_COMPUTE 190
#define REQUEST_CODE_GL_DISPATCH_COMPUTE_INDIRECT 191
#define REQUEST_CODE_GL_DRAW_ARRAYS 192
#define REQUEST_CODE_GL_DRAW_ARRAYS_INSTANCED 193
#define REQUEST_CODE_GL_DRAW_BUFFER 194
#define REQUEST_CODE_GL_DRAW_BUFFERS 195
#define REQUEST_CODE_GL_DRAW_ELEMENTS 196
#define REQUEST_CODE_GL_DRAW_ELEMENTS_BASE_VERTEX 197
#define REQUEST_CODE_GL_DRAW_ELEMENTS_INSTANCED 198
#define REQUEST_CODE_GL_DRAW_ELEMENTS_INSTANCED_BASE_VERTEX 199
#define REQUEST_CODE_GL_DRAW_PIXELS 200
#define REQUEST_CODE_GL_DRAW_RANGE_ELEMENTS 201
#define REQUEST_CODE_GL_DRAW_RANGE_ELEMENTS_BASE_VERTEX 202
#define REQUEST_CODE_GL_EDGE_FLAG 203
#define REQUEST_CODE_GL_EDGE_FLAG_POINTER 204
#define REQUEST_CODE_GL_EDGE_FLAGV 205
#define REQUEST_CODE_GL_ENABLE 206
#define REQUEST_CODE_GL_ENABLE_CLIENT_STATE 207
#define REQUEST_CODE_GL_ENABLE_VERTEX_ATTRIB_ARRAY 208
#define REQUEST_CODE_GL_ENABLEI 209
#define REQUEST_CODE_GL_END 210
#define REQUEST_CODE_GL_END_CONDITIONAL_RENDER 211
#define REQUEST_CODE_GL_END_LIST 212
#define REQUEST_CODE_GL_END_QUERY 213
#define REQUEST_CODE_GL_END_TRANSFORM_FEEDBACK 214
#define REQUEST_CODE_GL_EVAL_COORD2F 215
#define REQUEST_CODE_GL_EVAL_MESH1 216
#define REQUEST_CODE_GL_EVAL_MESH2 217
#define REQUEST_CODE_GL_EVAL_POINT1 218
#define REQUEST_CODE_GL_EVAL_POINT2 219
#define REQUEST_CODE_GL_FEEDBACK_BUFFER 220
#define REQUEST_CODE_GL_FENCE_SYNC 221
#define REQUEST_CODE_GL_FINISH 222
#define REQUEST_CODE_GL_FLUSH 223
#define REQUEST_CODE_GL_FLUSH_MAPPED_BUFFER_RANGE 224
#define REQUEST_CODE_GL_FOG_COORD_POINTER 225
#define REQUEST_CODE_GL_FOG_COORDF 226
#define REQUEST_CODE_GL_FOGF 227
#define REQUEST_CODE_GL_FOGFV 228
#define REQUEST_CODE_GL_FRAMEBUFFER_RENDERBUFFER 229
#define REQUEST_CODE_GL_FRAMEBUFFER_TEXTURE 230
#define REQUEST_CODE_GL_FRAMEBUFFER_TEXTURE2D 231
#define REQUEST_CODE_GL_FRAMEBUFFER_TEXTURE3D 232
#define REQUEST_CODE_GL_FRAMEBUFFER_TEXTURE_LAYER 233
#define REQUEST_CODE_GL_FRONT_FACE 234
#define REQUEST_CODE_GL_FRUSTUM 235
#define REQUEST_CODE_GL_GEN_BUFFERS 236
#define REQUEST_CODE_GL_GEN_FRAMEBUFFERS 237
#define REQUEST_CODE_GL_GEN_LISTS 238
#define REQUEST_CODE_GL_GEN_PROGRAMS_ARB 239
#define REQUEST_CODE_GL_GEN_QUERIES 240
#define REQUEST_CODE_GL_GEN_RENDERBUFFERS 241
#define REQUEST_CODE_GL_GEN_SAMPLERS 242
#define REQUEST_CODE_GL_GEN_TEXTURES 243
#define REQUEST_CODE_GL_GEN_VERTEX_ARRAYS 244
#define REQUEST_CODE_GL_GENERATE_MIPMAP 245
#define REQUEST_CODE_GL_GET_ACTIVE_ATTRIB 246
#define REQUEST_CODE_GL_GET_ACTIVE_UNIFORM 247
#define REQUEST_CODE_GL_GET_ACTIVE_UNIFORM_BLOCK_NAME 248
#define REQUEST_CODE_GL_GET_ACTIVE_UNIFORM_BLOCKIV 249
#define REQUEST_CODE_GL_GET_ACTIVE_UNIFORM_NAME 250
#define REQUEST_CODE_GL_GET_ACTIVE_UNIFORMSIV 251
#define REQUEST_CODE_GL_GET_ATTACHED_SHADERS 252
#define REQUEST_CODE_GL_GET_ATTRIB_LOCATION 253
#define REQUEST_CODE_GL_GET_BOOLEANI_V 254
#define REQUEST_CODE_GL_GET_BOOLEANV 255
#define REQUEST_CODE_GL_GET_CLIP_PLANE 256
#define REQUEST_CODE_GL_GET_COMPRESSED_TEX_IMAGE 257
#define REQUEST_CODE_GL_GET_ERROR 258
#define REQUEST_CODE_GL_GET_FLOATV 259
#define REQUEST_CODE_GL_GET_FRAG_DATA_INDEX 260
#define REQUEST_CODE_GL_GET_FRAG_DATA_LOCATION 261
#define REQUEST_CODE_GL_GET_FRAMEBUFFER_ATTACHMENT_PARAMETERIV 262
#define REQUEST_CODE_GL_GET_HANDLE_ARB 263
#define REQUEST_CODE_GL_GET_INFO_LOG_ARB 264
#define REQUEST_CODE_GL_GET_INTEGER64I_V 265
#define REQUEST_CODE_GL_GET_INTEGER64V 266
#define REQUEST_CODE_GL_GET_INTEGERI_V 267
#define REQUEST_CODE_GL_GET_INTEGERV 268
#define REQUEST_CODE_GL_GET_INTERNALFORMATIV 269
#define REQUEST_CODE_GL_GET_LIGHTFV 270
#define REQUEST_CODE_GL_GET_LIGHTIV 271
#define REQUEST_CODE_GL_GET_MAPDV 272
#define REQUEST_CODE_GL_GET_MAPFV 273
#define REQUEST_CODE_GL_GET_MAPIV 274
#define REQUEST_CODE_GL_GET_MATERIALFV 275
#define REQUEST_CODE_GL_GET_MATERIALIV 276
#define REQUEST_CODE_GL_GET_MULTISAMPLEFV 277
#define REQUEST_CODE_GL_GET_OBJECT_PARAMETERIV_ARB 278
#define REQUEST_CODE_GL_GET_PIXEL_MAPFV 279
#define REQUEST_CODE_GL_GET_PIXEL_MAPUIV 280
#define REQUEST_CODE_GL_GET_PIXEL_MAPUSV 281
#define REQUEST_CODE_GL_GET_POINTERV 282
#define REQUEST_CODE_GL_GET_POLYGON_STIPPLE 283
#define REQUEST_CODE_GL_GET_PROGRAM_ENV_PARAMETERDV_ARB 284
#define REQUEST_CODE_GL_GET_PROGRAM_ENV_PARAMETERFV_ARB 285
#define REQUEST_CODE_GL_GET_PROGRAM_INFO_LOG 286
#define REQUEST_CODE_GL_GET_PROGRAM_LOCAL_PARAMETERDV_ARB 287
#define REQUEST_CODE_GL_GET_PROGRAM_LOCAL_PARAMETERFV_ARB 288
#define REQUEST_CODE_GL_GET_PROGRAM_STRING_ARB 289
#define REQUEST_CODE_GL_GET_PROGRAMIV 290
#define REQUEST_CODE_GL_GET_QUERY_OBJECTUIV 291
#define REQUEST_CODE_GL_GET_QUERYIV 292
#define REQUEST_CODE_GL_GET_RENDERBUFFER_PARAMETERIV 293
#define REQUEST_CODE_GL_GET_SAMPLER_PARAMETERFV 294
#define REQUEST_CODE_GL_GET_SHADER_INFO_LOG 295
#define REQUEST_CODE_GL_GET_SHADER_PRECISION_FORMAT 296
#define REQUEST_CODE_GL_GET_SHADER_SOURCE 297
#define REQUEST_CODE_GL_GET_SHADERIV 298
#define REQUEST_CODE_GL_GET_STRING 299
#define REQUEST_CODE_GL_GET_SYNCIV 300
#define REQUEST_CODE_GL_GET_TEX_ENVFV 301
#define REQUEST_CODE_GL_GET_TEX_GENFV 302
#define REQUEST_CODE_GL_GET_TEX_IMAGE 303
#define REQUEST_CODE_GL_GET_TEX_LEVEL_PARAMETERFV 304
#define REQUEST_CODE_GL_GET_TEX_PARAMETERFV 305
#define REQUEST_CODE_GL_GET_TRANSFORM_FEEDBACK_VARYING 306
#define REQUEST_CODE_GL_GET_UNIFORM_BLOCK_INDEX 307
#define REQUEST_CODE_GL_GET_UNIFORM_INDICES 308
#define REQUEST_CODE_GL_GET_UNIFORM_LOCATION 309
#define REQUEST_CODE_GL_GET_UNIFORMFV 310
#define REQUEST_CODE_GL_GET_UNIFORMIV 311
#define REQUEST_CODE_GL_GET_UNIFORMUIV 312
#define REQUEST_CODE_GL_GET_VERTEX_ATTRIB_IIV 313
#define REQUEST_CODE_GL_GET_VERTEX_ATTRIB_IUIV 314
#define REQUEST_CODE_GL_GET_VERTEX_ATTRIB_POINTERV 315
#define REQUEST_CODE_GL_GET_VERTEX_ATTRIBDV 316
#define REQUEST_CODE_GL_GET_VERTEX_ATTRIBFV 317
#define REQUEST_CODE_GL_GET_VERTEX_ATTRIBIV 318
#define REQUEST_CODE_GL_HINT 319
#define REQUEST_CODE_GL_INDEX_MASK 320
#define REQUEST_CODE_GL_INDEX_POINTER 321
#define REQUEST_CODE_GL_INDEXF 322
#define REQUEST_CODE_GL_INIT_NAMES 323
#define REQUEST_CODE_GL_INTERLEAVED_ARRAYS 324
#define REQUEST_CODE_GL_IS_BUFFER 325
#define REQUEST_CODE_GL_IS_ENABLED 326
#define REQUEST_CODE_GL_IS_ENABLEDI 327
#define REQUEST_CODE_GL_IS_FRAMEBUFFER 328
#define REQUEST_CODE_GL_IS_LIST 329
#define REQUEST_CODE_GL_IS_PROGRAM 330
#define REQUEST_CODE_GL_IS_QUERY 331
#define REQUEST_CODE_GL_IS_RENDERBUFFER 332
#define REQUEST_CODE_GL_IS_SAMPLER 333
#define REQUEST_CODE_GL_IS_SHADER 334
#define REQUEST_CODE_GL_IS_SYNC 335
#define REQUEST_CODE_GL_IS_TEXTURE 336
#define REQUEST_CODE_GL_IS_VERTEX_ARRAY 337
#define REQUEST_CODE_GL_LIGHT_MODELF 338
#define REQUEST_CODE_GL_LIGHT_MODELFV 339
#define REQUEST_CODE_GL_LIGHT_MODELI 340
#define REQUEST_CODE_GL_LIGHT_MODELIV 341
#define REQUEST_CODE_GL_LIGHTF 342
#define REQUEST_CODE_GL_LIGHTFV 343
#define REQUEST_CODE_GL_LINE_STIPPLE 344
#define REQUEST_CODE_GL_LINE_WIDTH 345
#define REQUEST_CODE_GL_LINK_PROGRAM 346
#define REQUEST_CODE_GL_LIST_BASE 347
#define REQUEST_CODE_GL_LOAD_IDENTITY 348
#define REQUEST_CODE_GL_LOAD_MATRIXF 349
#define REQUEST_CODE_GL_LOAD_NAME 350
#define REQUEST_CODE_GL_LOAD_TRANSPOSE_MATRIXF 351
#define REQUEST_CODE_GL_LOGIC_OP 352
#define REQUEST_CODE_GL_MAP1D 353
#define REQUEST_CODE_GL_MAP1F 354
#define REQUEST_CODE_GL_MAP2D 355
#define REQUEST_CODE_GL_MAP2F 356
#define REQUEST_CODE_GL_MAP_GRID1D 357
#define REQUEST_CODE_GL_MAP_GRID1F 358
#define REQUEST_CODE_GL_MAP_GRID2D 359
#define REQUEST_CODE_GL_MAP_GRID2F 360
#define REQUEST_CODE_GL_MATERIALF 361
#define REQUEST_CODE_GL_MATERIALFV 362
#define REQUEST_CODE_GL_MATRIX_MODE 363
#define REQUEST_CODE_GL_MIN_SAMPLE_SHADING 364
#define REQUEST_CODE_GL_MULT_MATRIXF 365
#define REQUEST_CODE_GL_MULT_TRANSPOSE_MATRIXF 366
#define REQUEST_CODE_GL_MULTI_DRAW_ELEMENTS_BASE_VERTEX 367
#define REQUEST_CODE_GL_MULTI_TEX_COORD4F 368
#define REQUEST_CODE_GL_NEW_LIST 369
#define REQUEST_CODE_GL_NORMAL3F 370
#define REQUEST_CODE_GL_NORMAL_POINTER 371
#define REQUEST_CODE_GL_ORTHO 372
#define REQUEST_CODE_GL_PASS_THROUGH 373
#define REQUEST_CODE_GL_PATCH_PARAMETERFV 374
#define REQUEST_CODE_GL_PATCH_PARAMETERI 375
#define REQUEST_CODE_GL_PIXEL_MAPFV 376
#define REQUEST_CODE_GL_PIXEL_MAPUIV 377
#define REQUEST_CODE_GL_PIXEL_MAPUSV 378
#define REQUEST_CODE_GL_PIXEL_STOREI 379
#define REQUEST_CODE_GL_PIXEL_TRANSFERF 380
#define REQUEST_CODE_GL_PIXEL_TRANSFERI 381
#define REQUEST_CODE_GL_PIXEL_ZOOM 382
#define REQUEST_CODE_GL_POINT_PARAMETERF 383
#define REQUEST_CODE_GL_POINT_PARAMETERFV 384
#define REQUEST_CODE_GL_POINT_PARAMETERI 385
#define REQUEST_CODE_GL_POINT_PARAMETERIV 386
#define REQUEST_CODE_GL_POINT_SIZE 387
#define REQUEST_CODE_GL_POLYGON_MODE 388
#define REQUEST_CODE_GL_POLYGON_OFFSET 389
#define REQUEST_CODE_GL_POLYGON_STIPPLE 390
#define REQUEST_CODE_GL_POP_ATTRIB 391
#define REQUEST_CODE_GL_POP_CLIENT_ATTRIB 392
#define REQUEST_CODE_GL_POP_MATRIX 393
#define REQUEST_CODE_GL_POP_NAME 394
#define REQUEST_CODE_GL_PRIORITIZE_TEXTURES 395
#define REQUEST_CODE_GL_PROGRAM_ENV_PARAMETER4F_ARB 396
#define REQUEST_CODE_GL_PROGRAM_LOCAL_PARAMETER4F_ARB 397
#define REQUEST_CODE_GL_PROGRAM_STRING_ARB 398
#define REQUEST_CODE_GL_PROVOKING_VERTEX 399
#define REQUEST_CODE_GL_PUSH_ATTRIB 400
#define REQUEST_CODE_GL_PUSH_CLIENT_ATTRIB 401
#define REQUEST_CODE_GL_PUSH_MATRIX 402
#define REQUEST_CODE_GL_PUSH_NAME 403
#define REQUEST_CODE_GL_QUERY_COUNTER 404
#define REQUEST_CODE_GL_RASTER_POS4F 405
#define REQUEST_CODE_GL_READ_BUFFER 406
#define REQUEST_CODE_GL_READ_PIXELS 407
#define REQUEST_CODE_GL_RELEASE_SHADER_COMPILER 408
#define REQUEST_CODE_GL_RENDER_MODE 409
#define REQUEST_CODE_GL_RENDERBUFFER_STORAGE 410
#define REQUEST_CODE_GL_RENDERBUFFER_STORAGE_MULTISAMPLE 411
#define REQUEST_CODE_GL_ROTATEF 412
#define REQUEST_CODE_GL_SAMPLE_COVERAGE 413
#define REQUEST_CODE_GL_SAMPLE_MASKI 414
#define REQUEST_CODE_GL_SAMPLER_PARAMETERF 415
#define REQUEST_CODE_GL_SAMPLER_PARAMETERFV 416
#define REQUEST_CODE_GL_SCALEF 417
#define REQUEST_CODE_GL_SCISSOR 418
#define REQUEST_CODE_GL_SECONDARY_COLOR3F 419
#define REQUEST_CODE_GL_SECONDARY_COLOR_POINTER 420
#define REQUEST_CODE_GL_SELECT_BUFFER 421
#define REQUEST_CODE_GL_SHADE_MODEL 422
#define REQUEST_CODE_GL_SHADER_BINARY 423
#define REQUEST_CODE_GL_SHADER_SOURCE 424
#define REQUEST_CODE_GL_STENCIL_FUNC 425
#define REQUEST_CODE_GL_STENCIL_FUNC_SEPARATE 426
#define REQUEST_CODE_GL_STENCIL_MASK 427
#define REQUEST_CODE_GL_STENCIL_MASK_SEPARATE 428
#define REQUEST_CODE_GL_STENCIL_OP 429
#define REQUEST_CODE_GL_STENCIL_OP_SEPARATE 430
#define REQUEST_CODE_GL_TEX_BUFFER 431
#define REQUEST_CODE_GL_TEX_COORD4F 432
#define REQUEST_CODE_GL_TEX_COORD_POINTER 433
#define REQUEST_CODE_GL_TEX_ENVF 434
#define REQUEST_CODE_GL_TEX_ENVFV 435
#define REQUEST_CODE_GL_TEX_GENF 436
#define REQUEST_CODE_GL_TEX_GENFV 437
#define REQUEST_CODE_GL_TEX_IMAGE2D 438
#define REQUEST_CODE_GL_TEX_IMAGE2DMULTISAMPLE 439
#define REQUEST_CODE_GL_TEX_IMAGE3D 440
#define REQUEST_CODE_GL_TEX_IMAGE3DMULTISAMPLE 441
#define REQUEST_CODE_GL_TEX_PARAMETERF 442
#define REQUEST_CODE_GL_TEX_PARAMETERFV 443
#define REQUEST_CODE_GL_TEX_SUB_IMAGE2D 444
#define REQUEST_CODE_GL_TEX_SUB_IMAGE3D 445
#define REQUEST_CODE_GL_TRANSFORM_FEEDBACK_VARYINGS 446
#define REQUEST_CODE_GL_TRANSLATEF 447
#define REQUEST_CODE_GL_UNIFORM1F 448
#define REQUEST_CODE_GL_UNIFORM1FV 449
#define REQUEST_CODE_GL_UNIFORM1I 450
#define REQUEST_CODE_GL_UNIFORM1IV 451
#define REQUEST_CODE_GL_UNIFORM1UI 452
#define REQUEST_CODE_GL_UNIFORM1UIV 453
#define REQUEST_CODE_GL_UNIFORM2F 454
#define REQUEST_CODE_GL_UNIFORM2FV 455
#define REQUEST_CODE_GL_UNIFORM2I 456
#define REQUEST_CODE_GL_UNIFORM2IV 457
#define REQUEST_CODE_GL_UNIFORM2UI 458
#define REQUEST_CODE_GL_UNIFORM2UIV 459
#define REQUEST_CODE_GL_UNIFORM3F 460
#define REQUEST_CODE_GL_UNIFORM3FV 461
#define REQUEST_CODE_GL_UNIFORM3I 462
#define REQUEST_CODE_GL_UNIFORM3IV 463
#define REQUEST_CODE_GL_UNIFORM3UI 464
#define REQUEST_CODE_GL_UNIFORM3UIV 465
#define REQUEST_CODE_GL_UNIFORM4F 466
#define REQUEST_CODE_GL_UNIFORM4FV 467
#define REQUEST_CODE_GL_UNIFORM4I 468
#define REQUEST_CODE_GL_UNIFORM4IV 469
#define REQUEST_CODE_GL_UNIFORM4UI 470
#define REQUEST_CODE_GL_UNIFORM4UIV 471
#define REQUEST_CODE_GL_UNIFORM_BLOCK_BINDING 472
#define REQUEST_CODE_GL_UNIFORM_MATRIX2FV 473
#define REQUEST_CODE_GL_UNIFORM_MATRIX2X3FV 474
#define REQUEST_CODE_GL_UNIFORM_MATRIX2X4FV 475
#define REQUEST_CODE_GL_UNIFORM_MATRIX3FV 476
#define REQUEST_CODE_GL_UNIFORM_MATRIX3X2FV 477
#define REQUEST_CODE_GL_UNIFORM_MATRIX3X4FV 478
#define REQUEST_CODE_GL_UNIFORM_MATRIX4FV 479
#define REQUEST_CODE_GL_UNIFORM_MATRIX4X2FV 480
#define REQUEST_CODE_GL_UNIFORM_MATRIX4X3FV 481
#define REQUEST_CODE_GL_USE_PROGRAM 482
#define REQUEST_CODE_GL_VALIDATE_PROGRAM 483
#define REQUEST_CODE_GL_VERTEX4F 484
#define REQUEST_CODE_GL_VERTEX_ATTRIB1F 485
#define REQUEST_CODE_GL_VERTEX_ATTRIB2F 486
#define REQUEST_CODE_GL_VERTEX_ATTRIB3F 487
#define REQUEST_CODE_GL_VERTEX_ATTRIB4NBV 488
#define REQUEST_CODE_GL_VERTEX_ATTRIB4NIV 489
#define REQUEST_CODE_GL_VERTEX_ATTRIB4NSV 490
#define REQUEST_CODE_GL_VERTEX_ATTRIB4NUB 491
#define REQUEST_CODE_GL_VERTEX_ATTRIB4NUBV 492
#define REQUEST_CODE_GL_VERTEX_ATTRIB4NUIV 493
#define REQUEST_CODE_GL_VERTEX_ATTRIB4NUSV 494
#define REQUEST_CODE_GL_VERTEX_ATTRIB4F 495
#define REQUEST_CODE_GL_VERTEX_ATTRIB_DIVISOR 496
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I1I 497
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I1IV 498
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I1UI 499
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I1UIV 500
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I2I 501
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I2IV 502
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I2UI 503
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I2UIV 504
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I3I 505
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I3IV 506
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I3UI 507
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I3UIV 508
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I4BV 509
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I4I 510
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I4IV 511
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I4SV 512
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I4UBV 513
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I4UI 514
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I4UIV 515
#define REQUEST_CODE_GL_VERTEX_ATTRIB_I4USV 516
#define REQUEST_CODE_GL_VERTEX_ATTRIB_IPOINTER 517
#define REQUEST_CODE_GL_VERTEX_ATTRIB_POINTER 518
#define REQUEST_CODE_GL_VERTEX_POINTER 519
#define REQUEST_CODE_GL_VIEWPORT 520
#define REQUEST_CODE_GL_WAIT_SYNC 521
#define REQUEST_CODE_GL_WINDOW_POS3F 522

#if DEBUG_MODE
static const char* requestCodeStrings[] = {
    "glAccum",
    "glActiveStencilFaceEXT",
    "glActiveTexture",
    "glAlphaFunc",
    "glArrayElement",
    "glAttachShader",
    "glBegin",
    "glBeginConditionalRender",
    "glBeginQuery",
    "glBeginTransformFeedback",
    "glBindAttribLocation",
    "glBindBuffer",
    "glBindBufferBase",
    "glBindBufferRange",
    "glBindFragDataLocation",
    "glBindFragDataLocationIndexed",
    "glBindFramebuffer",
    "glBindProgramARB",
    "glBindRenderbuffer",
    "glBindSampler",
    "glBindTexture",
    "glBindVertexArray",
    "glBitmap",
    "glBlendColor",
    "glBlendEquation",
    "glBlendEquationSeparate",
    "glBlendEquationSeparatei",
    "glBlendEquationi",
    "glBlendFunc",
    "glBlendFuncSeparate",
    "glBlendFuncSeparatei",
    "glBlendFunci",
    "glBlitFramebuffer",
    "glBufferData",
    "glBufferStorage",
    "glBufferSubData",
    "glCallList",
    "glCallLists",
    "glCheckFramebufferStatus",
    "glClampColor",
    "glClear",
    "glClearAccum",
    "glClearBufferfi",
    "glClearBufferfv",
    "glClearBufferiv",
    "glClearBufferuiv",
    "glClearColor",
    "glClearDepthf",
    "glClearIndex",
    "glClearStencil",
    "glClientActiveTexture",
    "glClientWaitSync",
    "glClipPlane",
    "glColor4f",
    "glColorMask",
    "glColorMaski",
    "glColorMaterial",
    "glColorPointer",
    "glCompileShader",
    "glCompressedTexImage2D",
    "glCompressedTexSubImage2D",
    "glCopyBufferSubData",
    "glCopyPixels",
    "glCopyTexImage2D",
    "glCopyTexSubImage2D",
    "glCopyTexSubImage3D",
    "glCreateProgram",
    "glCreateShader",
    "glCullFace",
    "glDeleteBuffers",
    "glDeleteFramebuffers",
    "glDeleteLists",
    "glDeleteObjectARB",
    "glDeleteProgram",
    "glDeleteProgramsARB",
    "glDeleteQueries",
    "glDeleteRenderbuffers",
    "glDeleteSamplers",
    "glDeleteShader",
    "glDeleteSync",
    "glDeleteTextures",
    "glDeleteVertexArrays",
    "glDepthFunc",
    "glDepthMask",
    "glDepthRangef",
    "glDetachShader",
    "glDisable",
    "glDisableClientState",
    "glDisableVertexAttribArray",
    "glDisablei",
    "glDispatchCompute",
    "glDispatchComputeIndirect",
    "glDrawArrays",
    "glDrawArraysInstanced",
    "glDrawBuffer",
    "glDrawBuffers",
    "glDrawElements",
    "glDrawElementsBaseVertex",
    "glDrawElementsInstanced",
    "glDrawElementsInstancedBaseVertex",
    "glDrawPixels",
    "glDrawRangeElements",
    "glDrawRangeElementsBaseVertex",
    "glEdgeFlag",
    "glEdgeFlagPointer",
    "glEdgeFlagv",
    "glEnable",
    "glEnableClientState",
    "glEnableVertexAttribArray",
    "glEnablei",
    "glEnd",
    "glEndConditionalRender",
    "glEndList",
    "glEndQuery",
    "glEndTransformFeedback",
    "glEvalCoord2f",
    "glEvalMesh1",
    "glEvalMesh2",
    "glEvalPoint1",
    "glEvalPoint2",
    "glFeedbackBuffer",
    "glFenceSync",
    "glFinish",
    "glFlush",
    "glFlushMappedBufferRange",
    "glFogCoordPointer",
    "glFogCoordf",
    "glFogf",
    "glFogfv",
    "glFramebufferRenderbuffer",
    "glFramebufferTexture",
    "glFramebufferTexture2D",
    "glFramebufferTexture3D",
    "glFramebufferTextureLayer",
    "glFrontFace",
    "glFrustum",
    "glGenBuffers",
    "glGenFramebuffers",
    "glGenLists",
    "glGenProgramsARB",
    "glGenQueries",
    "glGenRenderbuffers",
    "glGenSamplers",
    "glGenTextures",
    "glGenVertexArrays",
    "glGenerateMipmap",
    "glGetActiveAttrib",
    "glGetActiveUniform",
    "glGetActiveUniformBlockName",
    "glGetActiveUniformBlockiv",
    "glGetActiveUniformName",
    "glGetActiveUniformsiv",
    "glGetAttachedShaders",
    "glGetAttribLocation",
    "glGetBooleani_v",
    "glGetBooleanv",
    "glGetClipPlane",
    "glGetCompressedTexImage",
    "glGetError",
    "glGetFloatv",
    "glGetFragDataIndex",
    "glGetFragDataLocation",
    "glGetFramebufferAttachmentParameteriv",
    "glGetHandleARB",
    "glGetInfoLogARB",
    "glGetInteger64i_v",
    "glGetInteger64v",
    "glGetIntegeri_v",
    "glGetIntegerv",
    "glGetInternalformativ",
    "glGetLightfv",
    "glGetLightiv",
    "glGetMapdv",
    "glGetMapfv",
    "glGetMapiv",
    "glGetMaterialfv",
    "glGetMaterialiv",
    "glGetMultisamplefv",
    "glGetObjectParameterivARB",
    "glGetPixelMapfv",
    "glGetPixelMapuiv",
    "glGetPixelMapusv",
    "glGetPointerv",
    "glGetPolygonStipple",
    "glGetProgramEnvParameterdvARB",
    "glGetProgramEnvParameterfvARB",
    "glGetProgramInfoLog",
    "glGetProgramLocalParameterdvARB",
    "glGetProgramLocalParameterfvARB",
    "glGetProgramStringARB",
    "glGetProgramiv",
    "glGetQueryObjectuiv",
    "glGetQueryiv",
    "glGetRenderbufferParameteriv",
    "glGetSamplerParameterfv",
    "glGetShaderInfoLog",
    "glGetShaderPrecisionFormat",
    "glGetShaderSource",
    "glGetShaderiv",
    "glGetString",
    "glGetSynciv",
    "glGetTexEnvfv",
    "glGetTexGenfv",
    "glGetTexImage",
    "glGetTexLevelParameterfv",
    "glGetTexParameterfv",
    "glGetTransformFeedbackVarying",
    "glGetUniformBlockIndex",
    "glGetUniformIndices",
    "glGetUniformLocation",
    "glGetUniformfv",
    "glGetUniformiv",
    "glGetUniformuiv",
    "glGetVertexAttribIiv",
    "glGetVertexAttribIuiv",
    "glGetVertexAttribPointerv",
    "glGetVertexAttribdv",
    "glGetVertexAttribfv",
    "glGetVertexAttribiv",
    "glHint",
    "glIndexMask",
    "glIndexPointer",
    "glIndexf",
    "glInitNames",
    "glInterleavedArrays",
    "glIsBuffer",
    "glIsEnabled",
    "glIsEnabledi",
    "glIsFramebuffer",
    "glIsList",
    "glIsProgram",
    "glIsQuery",
    "glIsRenderbuffer",
    "glIsSampler",
    "glIsShader",
    "glIsSync",
    "glIsTexture",
    "glIsVertexArray",
    "glLightModelf",
    "glLightModelfv",
    "glLightModeli",
    "glLightModeliv",
    "glLightf",
    "glLightfv",
    "glLineStipple",
    "glLineWidth",
    "glLinkProgram",
    "glListBase",
    "glLoadIdentity",
    "glLoadMatrixf",
    "glLoadName",
    "glLoadTransposeMatrixf",
    "glLogicOp",
    "glMap1d",
    "glMap1f",
    "glMap2d",
    "glMap2f",
    "glMapGrid1d",
    "glMapGrid1f",
    "glMapGrid2d",
    "glMapGrid2f",
    "glMaterialf",
    "glMaterialfv",
    "glMatrixMode",
    "glMinSampleShading",
    "glMultMatrixf",
    "glMultTransposeMatrixf",
    "glMultiDrawElementsBaseVertex",
    "glMultiTexCoord4f",
    "glNewList",
    "glNormal3f",
    "glNormalPointer",
    "glOrtho",
    "glPassThrough",
    "glPatchParameterfv",
    "glPatchParameteri",
    "glPixelMapfv",
    "glPixelMapuiv",
    "glPixelMapusv",
    "glPixelStorei",
    "glPixelTransferf",
    "glPixelTransferi",
    "glPixelZoom",
    "glPointParameterf",
    "glPointParameterfv",
    "glPointParameteri",
    "glPointParameteriv",
    "glPointSize",
    "glPolygonMode",
    "glPolygonOffset",
    "glPolygonStipple",
    "glPopAttrib",
    "glPopClientAttrib",
    "glPopMatrix",
    "glPopName",
    "glPrioritizeTextures",
    "glProgramEnvParameter4fARB",
    "glProgramLocalParameter4fARB",
    "glProgramStringARB",
    "glProvokingVertex",
    "glPushAttrib",
    "glPushClientAttrib",
    "glPushMatrix",
    "glPushName",
    "glQueryCounter",
    "glRasterPos4f",
    "glReadBuffer",
    "glReadPixels",
    "glReleaseShaderCompiler",
    "glRenderMode",
    "glRenderbufferStorage",
    "glRenderbufferStorageMultisample",
    "glRotatef",
    "glSampleCoverage",
    "glSampleMaski",
    "glSamplerParameterf",
    "glSamplerParameterfv",
    "glScalef",
    "glScissor",
    "glSecondaryColor3f",
    "glSecondaryColorPointer",
    "glSelectBuffer",
    "glShadeModel",
    "glShaderBinary",
    "glShaderSource",
    "glStencilFunc",
    "glStencilFuncSeparate",
    "glStencilMask",
    "glStencilMaskSeparate",
    "glStencilOp",
    "glStencilOpSeparate",
    "glTexBuffer",
    "glTexCoord4f",
    "glTexCoordPointer",
    "glTexEnvf",
    "glTexEnvfv",
    "glTexGenf",
    "glTexGenfv",
    "glTexImage2D",
    "glTexImage2DMultisample",
    "glTexImage3D",
    "glTexImage3DMultisample",
    "glTexParameterf",
    "glTexParameterfv",
    "glTexSubImage2D",
    "glTexSubImage3D",
    "glTransformFeedbackVaryings",
    "glTranslatef",
    "glUniform1f",
    "glUniform1fv",
    "glUniform1i",
    "glUniform1iv",
    "glUniform1ui",
    "glUniform1uiv",
    "glUniform2f",
    "glUniform2fv",
    "glUniform2i",
    "glUniform2iv",
    "glUniform2ui",
    "glUniform2uiv",
    "glUniform3f",
    "glUniform3fv",
    "glUniform3i",
    "glUniform3iv",
    "glUniform3ui",
    "glUniform3uiv",
    "glUniform4f",
    "glUniform4fv",
    "glUniform4i",
    "glUniform4iv",
    "glUniform4ui",
    "glUniform4uiv",
    "glUniformBlockBinding",
    "glUniformMatrix2fv",
    "glUniformMatrix2x3fv",
    "glUniformMatrix2x4fv",
    "glUniformMatrix3fv",
    "glUniformMatrix3x2fv",
    "glUniformMatrix3x4fv",
    "glUniformMatrix4fv",
    "glUniformMatrix4x2fv",
    "glUniformMatrix4x3fv",
    "glUseProgram",
    "glValidateProgram",
    "glVertex4f",
    "glVertexAttrib1f",
    "glVertexAttrib2f",
    "glVertexAttrib3f",
    "glVertexAttrib4Nbv",
    "glVertexAttrib4Niv",
    "glVertexAttrib4Nsv",
    "glVertexAttrib4Nub",
    "glVertexAttrib4Nubv",
    "glVertexAttrib4Nuiv",
    "glVertexAttrib4Nusv",
    "glVertexAttrib4f",
    "glVertexAttribDivisor",
    "glVertexAttribI1i",
    "glVertexAttribI1iv",
    "glVertexAttribI1ui",
    "glVertexAttribI1uiv",
    "glVertexAttribI2i",
    "glVertexAttribI2iv",
    "glVertexAttribI2ui",
    "glVertexAttribI2uiv",
    "glVertexAttribI3i",
    "glVertexAttribI3iv",
    "glVertexAttribI3ui",
    "glVertexAttribI3uiv",
    "glVertexAttribI4bv",
    "glVertexAttribI4i",
    "glVertexAttribI4iv",
    "glVertexAttribI4sv",
    "glVertexAttribI4ubv",
    "glVertexAttribI4ui",
    "glVertexAttribI4uiv",
    "glVertexAttribI4usv",
    "glVertexAttribIPointer",
    "glVertexAttribPointer",
    "glVertexPointer",
    "glViewport",
    "glWaitSync",
    "glWindowPos3f",
};

static inline const char* requestCodeToString(short requestCode) {
    int index = requestCode - REQUEST_CODE_GL_CALL_START;
    return index >= 0 && index < REQUEST_CODE_GL_CALL_COUNT ? requestCodeStrings[index] : "Unknown";
}
#endif

#endif