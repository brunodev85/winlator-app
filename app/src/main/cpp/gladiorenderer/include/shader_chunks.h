#ifndef GLADIO_SHADER_CHUNKS_H
#define GLADIO_SHADER_CHUNKS_H

#define SHADER_CHUNK_FOG \
    "struct gd_FogParameters {\n" \
        "vec4 color;\n" \
        "float density;\n" \
        "float start;\n" \
        "float end;\n" \
        "float scale;\n" \
    "};\n" \
    "uniform gd_FogParameters gd_Fog;\n"

#define SHADER_CHUNK_POINT \
    "struct gd_PointParameters {\n" \
        "float size;\n" \
        "float sizeMin;\n" \
        "float sizeMax;\n" \
        "float fadeThresholdSize;\n" \
        "float distanceConstantAttenuation;\n" \
        "float distanceLinearAttenuation;\n" \
        "float distanceQuadraticAttenuation;\n" \
    "};\n" \
    "uniform gd_PointParameters gd_Point;\n"

#define SHADER_CHUNK_ALPHA_TEST \
    "#if GD_ALPHA_TEST\n" \
    "uniform vec2 gd_AlphaTest;\n" \
\
    "void applyAlphaTest(float alpha) {\n" \
        "int alphaTestFunc = int(gd_AlphaTest.x);\n" \
        "float alphaTestRef = gd_AlphaTest.y;\n" \
        "if (alphaTestFunc == " ALPHA_TEST_FUNC_ALWAYS " ||\n" \
        "(alphaTestFunc == " ALPHA_TEST_FUNC_LESS " && alpha < alphaTestRef) ||\n" \
        "(alphaTestFunc == " ALPHA_TEST_FUNC_EQUAL " && alpha == alphaTestRef) ||\n" \
        "(alphaTestFunc == " ALPHA_TEST_FUNC_LEQUAL " && alpha <= alphaTestRef) ||\n" \
        "(alphaTestFunc == " ALPHA_TEST_FUNC_GREATER " && alpha > alphaTestRef) ||\n" \
        "(alphaTestFunc == " ALPHA_TEST_FUNC_NOTEQUAL " && alpha != alphaTestRef) ||\n" \
        "(alphaTestFunc == " ALPHA_TEST_FUNC_GEQUAL " && alpha >= alphaTestRef)) return;\n" \
        "discard;\n" \
    "}\n" \
    "#endif\n"

#define SHADER_CHUNK_FTRANSFORM \
    "vec4 ftransform() {\n" \
        "return gd_ModelViewProjectionMatrix * gd_Vertex;\n" \
    "}\n"

#define SHADER_CHUNK_TEXGEN \
    "#if GD_TEXGEN\n" \
    "struct gd_TexGenParameters {\n" \
        "ivec3 mode;\n" \
        "vec4 planeS;\n" \
        "vec4 planeT;\n" \
        "vec4 planeR;\n" \
    "};\n" \
    "uniform gd_TexGenParameters gd_TexGen;\n" \
\
    "float generateTexCoord(lowp int componentIdx, float componentValue, int mode, vec4 plane) {\n" \
        "if (mode == " TEXGEN_MODE_OBJECT_LINEAR ") return dot(gd_Vertex, plane);\n" \
        "else if (mode == " TEXGEN_MODE_EYE_LINEAR ") {\n" \
            "vec4 mvPosition = gd_ModelViewMatrix * gd_Vertex;\n" \
            "return dot(mvPosition, plane);\n" \
        "}\n" \
        "else if (mode == " TEXGEN_MODE_SPHERE_MAP ") {\n" \
            "vec3 mvPosition = normalize(vec3(gd_ModelViewMatrix * gd_Vertex));\n" \
            "vec3 mvNormal = normalize(vec3(gd_ModelViewMatrix * vec4(gd_Normal, 0.0)));\n" \
            "vec3 reflectVec = mvPosition - mvNormal * 2.0 * dot(mvPosition, mvNormal);\n" \
            "reflectVec.z += 1.0;\n" \
            "float invM = 1.0 / (2.0 * length(reflectVec));\n" \
            "return reflectVec[componentIdx] * invM + 0.5;\n" \
        "}\n" \
        "else if (mode == " TEXGEN_MODE_REFLECTION_MAP ") {\n" \
            "vec3 mvPosition = normalize(vec3(gd_ModelViewMatrix * gd_Vertex));\n" \
            "vec3 mvNormal = normalize(vec3(gd_ModelViewMatrix * vec4(gd_Normal, 0.0)));\n" \
            "float d = 2.0 * dot(mvPosition, mvNormal);\n" \
            "return mvPosition[componentIdx] - mvNormal[componentIdx] * d;\n" \
        "}\n" \
        "else return componentValue;\n" \
    "}\n" \
\
    "vec4 applyTexCoord(vec4 texCoord, gd_TexGenParameters texGen) {\n" \
        "vec4 result = vec4(0.0, 0.0, 0.0, texCoord.w);\n" \
        "result.x = generateTexCoord(0, texCoord.x, texGen.mode.x, texGen.planeS);\n" \
        "result.y = generateTexCoord(1, texCoord.y, texGen.mode.y, texGen.planeT);\n" \
        "result.z = generateTexCoord(2, texCoord.z, texGen.mode.z, texGen.planeR);\n" \
        "return result;\n" \
    "}\n" \
    "#endif\n"

#define SHADER_CHUNK_MULTI_TEXCOORD \
    "#if GD_TEXGEN\n" \
        "vec4 gd_LocalTexCoord = applyTexCoord(gd_MultiTexCoord, gd_TexGen);\n" \
    "#else\n" \
        "vec4 gd_LocalTexCoord = gd_MultiTexCoord;\n" \
    "#endif\n"

#endif