package com.reliaquest.api.model.request;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request object for deleting an employee")
public record EmployeeDeleteRequest(
        @Schema(description = "Employee name to delete", example = "John Doe") String name) {}
