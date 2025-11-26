package com.reliaquest.api.model.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Employee data transfer object")
public record Employee(
        @Schema(description = "Unique employee identifier", example = "d005f39a-beb8-4390-afec-fd54e91d94ee") String id,
        @Schema(description = "Employee full name", example = "John Doe") @JsonProperty("employee_name")
                String employeeName,
        @Schema(description = "Employee annual salary", example = "75000") @JsonProperty("employee_salary")
                Integer employeeSalary,
        @Schema(description = "Employee age", example = "30", minimum = "16", maximum = "75")
                @JsonProperty("employee_age")
                Integer employeeAge,
        @Schema(description = "Employee job title", example = "Software Engineer") @JsonProperty("employee_title")
                String employeeTitle,
        @Schema(description = "Employee email address", example = "johnd@company.com") @JsonProperty("employee_email")
                String employeeEmail) {}
