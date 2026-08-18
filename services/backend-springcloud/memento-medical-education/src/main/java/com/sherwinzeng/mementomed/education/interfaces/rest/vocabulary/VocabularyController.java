package com.sherwinzeng.mementomed.education.interfaces.rest.vocabulary;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sherwinzeng.mementomed.common.application.i18n.MessageLocalizer;
import com.sherwinzeng.mementomed.education.application.vocabulary.MedicalDepartmentOption;
import com.sherwinzeng.mementomed.education.application.vocabulary.MedicalTermDifficultyOption;
import com.sherwinzeng.mementomed.education.application.vocabulary.MedicalTermPage;
import com.sherwinzeng.mementomed.education.application.vocabulary.MedicalTermView;
import com.sherwinzeng.mementomed.education.application.vocabulary.VocabularyQueryApplicationService;
import com.sherwinzeng.mementomed.common.interfaces.rest.ApiResponse;

/**
 * REST API for medical English vocabulary queries.
 *
 * @author Sherwin Zeng <zengxiangruiit@gmail.com>
 */
@Validated
@RestController
@RequestMapping("/api/v1/medical-education/vocabulary")
@Tag(name = "Medical Vocabulary", description = "Medical English vocabulary query APIs")
public class VocabularyController {
    private final VocabularyQueryApplicationService vocabularyQueryApplicationService;
    private final MessageLocalizer messageLocalizer;

    @Autowired
    public VocabularyController(
            VocabularyQueryApplicationService vocabularyQueryApplicationService,
            MessageLocalizer messageLocalizer
    ) {
        this.vocabularyQueryApplicationService = vocabularyQueryApplicationService;
        this.messageLocalizer = messageLocalizer;
    }

    /**
     * Lists medical departments available for vocabulary learning.
     *
     * @return department options
     */
    @GetMapping("/departments")
    @Operation(summary = "List medical departments", description = "Returns the complete vocabulary department catalog.")
    public ApiResponse<List<MedicalDepartmentOption>> listDepartments() {
        return ApiResponse.success(
                vocabularyQueryApplicationService.listDepartmentOptions(),
                successMessage()
        );
    }

    /**
     * Lists medical term difficulty options.
     *
     * @return difficulty options
     */
    @GetMapping("/difficulties")
    @Operation(summary = "List medical term difficulties", description = "Returns vocabulary difficulty options.")
    public ApiResponse<List<MedicalTermDifficultyOption>> listDifficulties() {
        return ApiResponse.success(
                vocabularyQueryApplicationService.listDifficultyOptions(),
                successMessage()
        );
    }

    /**
     * Lists enabled medical terms by department.
     *
     * @param departmentCode stable medical department code
     * @return enabled medical terms
     */
    @GetMapping("/terms")
    @Operation(
            summary = "List enabled medical terms by department",
            description = "Returns enabled medical English terms for one department."
    )
    public ApiResponse<List<MedicalTermView>> listTermsByDepartment(
            @Parameter(description = "Medical department code", example = "cardiovascular_medicine")
            @RequestParam
            @NotBlank
            String departmentCode
    ) {
        return ApiResponse.success(
                vocabularyQueryApplicationService.listEnabledTermsByDepartment(departmentCode),
                successMessage()
        );
    }

    /**
     * Lists enabled medical terms by department with pagination.
     *
     * @param departmentCode stable medical department code
     * @param pageSize number of terms requested, capped at 100
     * @param pageToken next-page token returned by the previous request
     * @return enabled medical terms page
     */
    @GetMapping("/terms/page")
    @Operation(
            summary = "List enabled medical terms by department page",
            description = "Returns up to 100 enabled medical English terms for one department."
    )
    public ApiResponse<MedicalTermPage> listTermsByDepartmentPage(
            @Parameter(description = "Medical department code", example = "cardiovascular_medicine")
            @RequestParam
            @NotBlank
            String departmentCode,
            @Parameter(description = "Page size, max 100", example = "100")
            @RequestParam(defaultValue = "100")
            @Min(1)
            @Max(100)
            Integer pageSize,
            @Parameter(description = "Next page token", example = "100")
            @RequestParam(defaultValue = "")
            String pageToken
    ) {
        return ApiResponse.success(
                vocabularyQueryApplicationService.listEnabledTermsByDepartmentPage(
                        departmentCode,
                        pageSize,
                        pageToken
                ),
                successMessage()
        );
    }

    /**
     * Gets one medical term by identifier.
     *
     * @param termId medical vocabulary term identifier
     * @return medical term detail
     */
    @GetMapping("/terms/{termId}")
    @Operation(summary = "Get medical term detail", description = "Returns one medical English vocabulary term.")
    public ApiResponse<MedicalTermView> getTerm(
            @Parameter(description = "Medical vocabulary term identifier", example = "2001")
            @PathVariable
            @Positive
            Long termId
    ) {
        return ApiResponse.success(vocabularyQueryApplicationService.getTermById(termId), successMessage());
    }

    private String successMessage() {
        return messageLocalizer.resolve("api.response.success");
    }
}
