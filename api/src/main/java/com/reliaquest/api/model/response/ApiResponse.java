package com.reliaquest.api.model.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Generic API response wrapper")
public record ApiResponse<T>(
        @Schema(description = "Response data") T data,
        @Schema(description = "Response status or message", example = "success") String status) {}
