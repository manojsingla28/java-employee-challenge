package com.reliaquest.api.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Request object for creating a new employee")
public record EmployeeCreateRequest(
        @Schema(description = "Employee full name", example = "John Doe", requiredMode = Schema.RequiredMode.REQUIRED)
                @NotBlank(message = "Name is required")
                String name,
        @Schema(description = "Employee annual salary", example = "75000", requiredMode = Schema.RequiredMode.REQUIRED)
                @NotNull(message = "Salary is required") @Positive(message = "Salary must be positive") Integer salary,
        @Schema(
                        description = "Employee age (16-75)",
                        example = "30",
                        requiredMode = Schema.RequiredMode.REQUIRED,
                        minimum = "16",
                        maximum = "75")
                @NotNull(message = "Age is required") @Min(value = 16, message = "Age must be at least 16")
                @Max(value = 75, message = "Age must not exceed 75")
                Integer age,
        @Schema(
                        description = "Employee job title",
                        example = "Software Engineer",
                        requiredMode = Schema.RequiredMode.REQUIRED)
                @NotBlank(message = "Title is required")
                String title) {}
