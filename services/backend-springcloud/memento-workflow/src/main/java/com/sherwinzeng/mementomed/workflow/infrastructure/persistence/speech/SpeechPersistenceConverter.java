package com.sherwinzeng.mementomed.workflow.infrastructure.persistence.speech;

import com.sherwinzeng.mementomed.workflow.domain.speech.MedicalTermAudioAsset;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechConfiguration;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTask;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechGenerationTaskStatus;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechRelease;
import com.sherwinzeng.mementomed.workflow.domain.speech.SpeechReleaseStatus;

/**
 * Converts speech workflow aggregates and entities without leaking persistence annotations.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
final class SpeechPersistenceConverter {
    private SpeechPersistenceConverter() {
    }

    static SpeechReleaseEntity toEntity(SpeechRelease release) {
        SpeechReleaseEntity entity = new SpeechReleaseEntity();
        entity.setReleaseId(release.releaseId());
        entity.setReleaseVersion(release.releaseVersion());
        entity.setProvider(release.configuration().provider());
        entity.setModel(release.configuration().model());
        entity.setVoice(release.configuration().voice());
        entity.setAudioFormat(release.configuration().format());
        entity.setSampleRate(release.configuration().sampleRate());
        entity.setReleaseStatus(release.status().name());
        entity.setTotalTaskCount(release.totalTaskCount());
        entity.setSucceededTaskCount(release.succeededTaskCount());
        entity.setReusedTaskCount(release.reusedTaskCount());
        entity.setFailedTaskCount(release.failedTaskCount());
        entity.setActivatedAt(release.activatedAt());
        entity.setCreatedAt(release.createdAt());
        entity.setUpdatedAt(release.updatedAt());
        entity.setVersion(release.version());
        return entity;
    }

    static SpeechRelease toDomain(SpeechReleaseEntity entity) {
        return SpeechRelease.rehydrate(
                entity.getReleaseId(),
                entity.getReleaseVersion(),
                new SpeechConfiguration(
                        entity.getProvider(),
                        entity.getModel(),
                        entity.getVoice(),
                        entity.getAudioFormat(),
                        entity.getSampleRate()),
                SpeechReleaseStatus.valueOf(entity.getReleaseStatus()),
                entity.getTotalTaskCount(),
                entity.getSucceededTaskCount(),
                entity.getReusedTaskCount(),
                entity.getFailedTaskCount(),
                entity.getActivatedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getVersion()
        );
    }

    static SpeechGenerationTaskEntity toEntity(SpeechGenerationTask task) {
        SpeechGenerationTaskEntity entity = new SpeechGenerationTaskEntity();
        entity.setTaskId(task.taskId());
        entity.setReleaseId(task.releaseId());
        entity.setTermId(task.termId());
        entity.setSpeechText(task.speechText());
        entity.setContentHash(task.contentHash());
        entity.setObjectKey(task.objectKey());
        entity.setTaskStatus(task.status().name());
        entity.setFailureCode(task.failureCode());
        entity.setFailureMessage(task.failureMessage());
        entity.setProviderRequestId(task.providerRequestId());
        entity.setDispatchedAt(task.dispatchedAt());
        entity.setCompletedAt(task.completedAt());
        entity.setCreatedAt(task.createdAt());
        entity.setUpdatedAt(task.updatedAt());
        return entity;
    }

    static SpeechGenerationTask toDomain(SpeechGenerationTaskEntity entity) {
        return SpeechGenerationTask.rehydrate(
                entity.getTaskId(),
                entity.getReleaseId(),
                entity.getTermId(),
                entity.getSpeechText(),
                entity.getContentHash(),
                entity.getObjectKey(),
                SpeechGenerationTaskStatus.valueOf(entity.getTaskStatus()),
                entity.getFailureCode(),
                entity.getFailureMessage(),
                entity.getProviderRequestId(),
                entity.getDispatchedAt(),
                entity.getCompletedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    static MedicalTermAudioAssetEntity toEntity(MedicalTermAudioAsset asset) {
        MedicalTermAudioAssetEntity entity = new MedicalTermAudioAssetEntity();
        entity.setAssetId(asset.assetId());
        entity.setReleaseId(asset.releaseId());
        entity.setTaskId(asset.taskId());
        entity.setTermId(asset.termId());
        entity.setContentHash(asset.contentHash());
        entity.setObjectKey(asset.objectKey());
        entity.setEtag(asset.etag());
        entity.setChecksum(asset.checksum());
        entity.setContentLength(asset.contentLength());
        entity.setDurationMs(asset.durationMs());
        entity.setProvider(asset.provider());
        entity.setModel(asset.model());
        entity.setVoice(asset.voice());
        entity.setAudioFormat(asset.format());
        entity.setSampleRate(asset.sampleRate());
        entity.setAssetStatus("READY");
        entity.setCreatedAt(asset.createdAt());
        return entity;
    }

    static MedicalTermAudioAsset toDomain(MedicalTermAudioAssetEntity entity) {
        return new MedicalTermAudioAsset(
                entity.getAssetId(),
                entity.getReleaseId(),
                entity.getTaskId(),
                entity.getTermId(),
                entity.getContentHash(),
                entity.getObjectKey(),
                entity.getEtag(),
                entity.getChecksum(),
                entity.getContentLength(),
                entity.getDurationMs(),
                entity.getProvider(),
                entity.getModel(),
                entity.getVoice(),
                entity.getAudioFormat(),
                entity.getSampleRate(),
                entity.getCreatedAt()
        );
    }
}
