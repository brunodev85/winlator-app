#ifndef VORTEK_ASYNC_PIPELINE_MANAGER_H
#define VORTEK_ASYNC_PIPELINE_MANAGER_H

#include "vortek.h"

typedef struct AsyncPipelineManager {
    pthread_mutex_t pendingPipelinesMutex;
    SparseArray64 pendingPipelines;
    SparseArray64 busyObjects;
} AsyncPipelineManager;

extern void AsyncPipelineManager_createGraphicsPipelines(VkContext* context);
extern void AsyncPipelineManager_createComputePipelines(VkContext* context);
extern VkPipeline AsyncPipelineManager_getHandle(AsyncPipelineManager* manager, uint64_t pipelineId);
extern bool AsyncPipelineManager_markVkObjectAsDestroyed(AsyncPipelineManager* manager, void* handle);
extern void AsyncPipelineManager_destroy(AsyncPipelineManager* manager);

#endif