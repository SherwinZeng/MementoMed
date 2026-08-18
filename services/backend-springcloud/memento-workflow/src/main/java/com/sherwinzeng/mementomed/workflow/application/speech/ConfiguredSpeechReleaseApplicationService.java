package com.sherwinzeng.mementomed.workflow.application.speech;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Internal management facade that prevents callers from hard-coding provider model or voice.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Service
public class ConfiguredSpeechReleaseApplicationService {
    private final SpeechGenerationProfileProvider profileProvider;
    private final SpeechReleaseWorkflowApplicationService workflowApplicationService;

    @Autowired
    public ConfiguredSpeechReleaseApplicationService(
            SpeechGenerationProfileProvider profileProvider,
            SpeechReleaseWorkflowApplicationService workflowApplicationService
    ) {
        this.profileProvider = Objects.requireNonNull(profileProvider, "profileProvider must not be null");
        this.workflowApplicationService = Objects.requireNonNull(
                workflowApplicationService, "workflowApplicationService must not be null");
    }

    public SpeechReleasePlan createRelease(
            String releaseVersion,
            List<SpeechReleaseTermCandidate> terms,
            String traceId
    ) {
        return workflowApplicationService.createRelease(new CreateSpeechReleaseCommand(
                releaseVersion,
                profileProvider.currentConfiguration(),
                terms,
                traceId));
    }
}
