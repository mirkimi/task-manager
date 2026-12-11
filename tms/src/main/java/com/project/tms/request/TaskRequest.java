package com.project.tms.request;

import com.project.tms.constant.ValidationConst;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TaskRequest {

    @NotBlank(message = ValidationConst.ID_IS_REQUIRED)
    private Long id;

    @NotBlank(message = ValidationConst.TITLE_IS_REQUIRED)
    private String title;

    @NotBlank(message = ValidationConst.DESC_IS_REQUIRED)
    private String description;

    @NotBlank(message = ValidationConst.STATUS_IS_REQUIRED)
    private String status;

    @NotBlank(message = ValidationConst.STARTDATE_IS_REQUIRED)
    private String startDate;

    @NotBlank(message = ValidationConst.ENDDATE_IS_REQUIRED)
    private String endDate;

}
