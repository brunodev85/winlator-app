#include "async_pipeline_manager.h"
#include "vortek_serializer.h"
#include "vulkan_helper.h"

typedef struct CreateGraphicsPipelinesRequest {
    VkContext* context;
    RingBuffer* responseRing;
    VkDevice device;
    VkPipelineCache pipelineCache;
    uint32_t pipelineCount;
    VkGraphicsPipelineCreateInfo* createInfos;
    MemoryPool memoryPool;
    ArraySet busyObjects;
} CreateGraphicsPipelinesRequest;

typedef struct CreateComputePipelinesRequest {
    VkContext* context;
    RingBuffer* responseRing;
    VkDevice device;
    VkPipelineCache pipelineCache;
    uint32_t pipelineCount;
    VkComputePipelineCreateInfo* createInfos;
    MemoryPool memoryPool;
} CreateComputePipelinesRequest;

typedef struct BusyObject {
    VkObjectType type;
    VkDevice device;
    uint32_t usedCount;
    bool destroyed;
} BusyObject;

#define ASYNC_CREATION_MIN_CODE_SIZE 25000

static uint64_t maxPendingPipelineId = 0xFFFFFFFFFFFF;

static void markVkObjectAsUnused(AsyncPipelineManager* manager, void* handle) {
    if (!handle) return;
    pthread_mutex_lock(&manager->pendingPipelinesMutex);
    BusyObject* busyObject = SparseArray64_get(&manager->busyObjects, (uint64_t)handle);
    if (busyObject && busyObject->usedCount > 0) busyObject->usedCount--;
    pthread_mutex_unlock(&manager->pendingPipelinesMutex);
}

static void markVkObjectAsBusy(AsyncPipelineManager* manager, VkObjectType type, VkDevice device, void* handle) {
    if (!handle) return;
    pthread_mutex_lock(&manager->pendingPipelinesMutex);
    const uint64_t key = (uint64_t)handle;
    BusyObject* busyObject = SparseArray64_get(&manager->busyObjects, key);
    if (!busyObject) {
        busyObject = calloc(1, sizeof(BusyObject));
        busyObject->type = type;
        busyObject->device = device;
        SparseArray64_put(&manager->busyObjects, key, busyObject);
    }
    busyObject->usedCount++;
    pthread_mutex_unlock(&manager->pendingPipelinesMutex);
}

static void destroyUnusedVkObjects(AsyncPipelineManager* manager) {
    for (int i = manager->busyObjects.size-1; i >= 0; i--) {
        BusyObject* busyObject = manager->busyObjects.entries[i].value;
        if (busyObject->destroyed && busyObject->usedCount == 0) {
            void* handle = (void*)manager->busyObjects.entries[i].key;
            destroyVkObject(busyObject->type, busyObject->device, handle);
            free(busyObject);
            SparseArray64_removeAt(&manager->busyObjects, i);
        }
    }
}

static void createGraphicsPipelinesThread(void* param) {
    CreateGraphicsPipelinesRequest* req = param;
    AsyncPipelineManager* manager = &req->context->asyncPipelineManager;
    ShaderInspector* shaderInspector = req->context->shaderInspector;
    VkPipeline pipelines[req->pipelineCount];
    VkResult result = VK_SUCCESS;
    int bufferSize = sizeof(VkResult) + req->pipelineCount * VK_HANDLE_BYTE_COUNT;
    char outputBuffer[bufferSize];
    bool asyncCreation = req->busyObjects.size > 0;

    for (int i = 0, j; i < req->pipelineCount; i++) {
        ShaderInspector_inspectShaderStages(shaderInspector, req->device, (VkPipelineShaderStageCreateInfo*)req->createInfos[i].pStages, req->createInfos[i].stageCount, req->createInfos[i].pVertexInputState);
    }

    uint64_t pendingPipelineIds[req->pipelineCount];
    if (asyncCreation) {
        *(int*)(outputBuffer + 0) = VK_NOT_READY;
        for (int i = 0, j = sizeof(VkResult); i < req->pipelineCount; i++, j += VK_HANDLE_BYTE_COUNT) {
            pthread_mutex_lock(&manager->pendingPipelinesMutex);
            pendingPipelineIds[i] = maxPendingPipelineId++;
            SparseArray64_put(&manager->pendingPipelines, pendingPipelineIds[i], NULL);
            pthread_mutex_unlock(&manager->pendingPipelinesMutex);
            *(uint64_t*)(outputBuffer + j) = pendingPipelineIds[i];
        }
        RingBuffer_write(req->responseRing, outputBuffer, bufferSize);
    }

    result = vulkanWrapper.vkCreateGraphicsPipelines(req->device, req->pipelineCache, req->pipelineCount, req->createInfos, NULL, pipelines);

    if (asyncCreation) {
        for (int i = 0; i < req->busyObjects.size; i++) markVkObjectAsUnused(manager, req->busyObjects.values[i]);
        ArraySet_free(&req->busyObjects, false);

        for (int i = 0; i < req->pipelineCount; i++) {
            pthread_mutex_lock(&manager->pendingPipelinesMutex);
            SparseArray64_put(&manager->pendingPipelines, pendingPipelineIds[i], pipelines[i]);
            pthread_mutex_unlock(&manager->pendingPipelinesMutex);
        }
    }
    else {
        *(int*)(outputBuffer + 0) = result;
        for (int i = 0, j = sizeof(VkResult); i < req->pipelineCount; i++, j += VK_HANDLE_BYTE_COUNT) {
            *(uint64_t*)(outputBuffer + j) = (uint64_t)pipelines[i];
        }
        RingBuffer_write(req->responseRing, outputBuffer, bufferSize);
    }

    mp_free(&req->memoryPool);
    free(req);
}

static void createComputePipelinesThread(void* param) {
    CreateComputePipelinesRequest* req = param;
    ShaderInspector* shaderInspector = req->context->shaderInspector;
    VkPipeline pipelines[req->pipelineCount];
    VkResult result = VK_SUCCESS;

    for (int i = 0; i < req->pipelineCount; i++) {
        ShaderInspector_inspectShaderStages(shaderInspector, req->device, (VkPipelineShaderStageCreateInfo*)&req->createInfos[i].stage, 1, NULL);
    }
    result = vulkanWrapper.vkCreateComputePipelines(req->device, req->pipelineCache, req->pipelineCount, req->createInfos, NULL, pipelines);
    mp_free(&req->memoryPool);

    int bufferSize = sizeof(VkResult) + req->pipelineCount * VK_HANDLE_BYTE_COUNT;
    char outputBuffer[bufferSize];

    *(int*)(outputBuffer + 0) = result;
    for (int i = 0, j = sizeof(VkResult); i < req->pipelineCount; i++, j += VK_HANDLE_BYTE_COUNT) {
        *(uint64_t*)(outputBuffer + j) = (uint64_t)pipelines[i];
    }

    RingBuffer_write(req->responseRing, outputBuffer, bufferSize);
    free(req);
}

void AsyncPipelineManager_createGraphicsPipelines(VkContext* context) {
    ringid_t ringId = *(ringid_t*)(context->inputBuffer + 0);
    CreateGraphicsPipelinesRequest* createPipelinesRequest = calloc(1, sizeof(CreateGraphicsPipelinesRequest));
    createPipelinesRequest->context = context;
    createPipelinesRequest->responseRing = context->ringPool[ringId].ring;

    char* inputBuffer = context->inputBuffer + sizeof(ringid_t);

    uint64_t deviceId = 0;
    uint64_t pipelineCacheId = 0;

    vt_unserialize_vkCreateGraphicsPipelines((VkDevice)&deviceId, (VkPipelineCache)&pipelineCacheId, &createPipelinesRequest->pipelineCount, NULL, NULL, NULL, inputBuffer, NULL);

    VkGraphicsPipelineCreateInfo* createInfos = mp_alloc(&createPipelinesRequest->memoryPool, createPipelinesRequest->pipelineCount * sizeof(VkGraphicsPipelineCreateInfo));
    vt_unserialize_vkCreateGraphicsPipelines(VK_NULL_HANDLE, VK_NULL_HANDLE, NULL, createInfos, NULL, NULL, inputBuffer, &createPipelinesRequest->memoryPool);
    createPipelinesRequest->createInfos = createInfos;
    createPipelinesRequest->device = VkObject_fromId(deviceId);
    createPipelinesRequest->pipelineCache = VkObject_fromId(pipelineCacheId);

    bool asyncCreation = false;
    if (context->asyncPipelineCreation) {
        for (int i = 0, j; i < createPipelinesRequest->pipelineCount && !asyncCreation; i++) {
            for (j = 0; j < createInfos[i].stageCount; j++) {
                VkPipelineShaderStageCreateInfo* stageInfo = (VkPipelineShaderStageCreateInfo*)&createInfos[i].pStages[j];
                if (stageInfo->module && ((ShaderModule*)stageInfo->module)->codeSize >= ASYNC_CREATION_MIN_CODE_SIZE) {
                    asyncCreation = true;
                    break;
                }
            }
        }
    }

    if (asyncCreation) {
        for (int i = 0, j; i < createPipelinesRequest->pipelineCount; i++) {
            for (j = 0; j < createInfos[i].stageCount; j++) {
                VkPipelineShaderStageCreateInfo* stageInfo = (VkPipelineShaderStageCreateInfo*)&createInfos[i].pStages[j];
                if (stageInfo->module) {
                    markVkObjectAsBusy(&context->asyncPipelineManager, VK_OBJECT_TYPE_SHADER_MODULE, createPipelinesRequest->device, stageInfo->module);
                    ArraySet_put(&createPipelinesRequest->busyObjects, stageInfo->module);
                }
            }
        }
    }

    ThreadPool_run(context->threadPool, createGraphicsPipelinesThread, createPipelinesRequest);
}

void AsyncPipelineManager_createComputePipelines(VkContext* context) {
    ringid_t ringId = *(ringid_t*)(context->inputBuffer + 0);
    CreateComputePipelinesRequest* createPipelinesRequest = calloc(1, sizeof(CreateComputePipelinesRequest));
    createPipelinesRequest->context = context;
    createPipelinesRequest->responseRing = context->ringPool[ringId].ring;

    char* inputBuffer = context->inputBuffer + sizeof(ringid_t);

    uint64_t deviceId = 0;
    uint64_t pipelineCacheId = 0;

    vt_unserialize_vkCreateComputePipelines((VkDevice)&deviceId, (VkPipelineCache)&pipelineCacheId, &createPipelinesRequest->pipelineCount, NULL, NULL, NULL, inputBuffer, NULL);
    VkComputePipelineCreateInfo* createInfos = mp_alloc(&createPipelinesRequest->memoryPool, createPipelinesRequest->pipelineCount * sizeof(VkComputePipelineCreateInfo));
    vt_unserialize_vkCreateComputePipelines(VK_NULL_HANDLE, VK_NULL_HANDLE, NULL, createInfos, NULL, NULL, inputBuffer, &createPipelinesRequest->memoryPool);
    createPipelinesRequest->createInfos = createInfos;
    createPipelinesRequest->device = VkObject_fromId(deviceId);
    createPipelinesRequest->pipelineCache = VkObject_fromId(pipelineCacheId);

    ThreadPool_run(context->threadPool, createComputePipelinesThread, createPipelinesRequest);
}

VkPipeline AsyncPipelineManager_getHandle(AsyncPipelineManager* manager, uint64_t pipelineId) {
    VkPipeline pipeline;
    pthread_mutex_lock(&manager->pendingPipelinesMutex);

    if (SparseArray64_indexOfKey(&manager->pendingPipelines, pipelineId) < 0) {
        pipeline = VkObject_fromId(pipelineId);
        goto unlock;
    }

    pipeline = SparseArray64_get(&manager->pendingPipelines, pipelineId);
    if (pipeline) {
        destroyUnusedVkObjects(manager);
        SparseArray64_remove(&manager->pendingPipelines, pipelineId);
    }

unlock:
    pthread_mutex_unlock(&manager->pendingPipelinesMutex);
    return pipeline;
}

bool AsyncPipelineManager_markVkObjectAsDestroyed(AsyncPipelineManager* manager, void* handle) {
    if (!handle || manager->busyObjects.size == 0) return false;
    pthread_mutex_lock(&manager->pendingPipelinesMutex);
    BusyObject* busyObject = SparseArray64_get(&manager->busyObjects, (uint64_t)handle);
    bool marked = false;
    if (busyObject && busyObject->usedCount > 0) {
        busyObject->destroyed = true;
        marked = true;
    }
    pthread_mutex_unlock(&manager->pendingPipelinesMutex);
    return marked;
}

void AsyncPipelineManager_destroy(AsyncPipelineManager* manager) {
    destroyUnusedVkObjects(manager);
    SparseArray64_free(&manager->pendingPipelines, true);
    pthread_mutex_destroy(&manager->pendingPipelinesMutex);
}