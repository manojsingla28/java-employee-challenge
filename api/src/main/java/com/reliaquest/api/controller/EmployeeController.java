package com.reliaquest.api.controller;

import com.reliaquest.api.exception.ErrorResponse;
import com.reliaquest.api.model.request.EmployeeCreateRequest;
import com.reliaquest.api.model.response.Employee;
import com.reliaquest.api.service.EmployeeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/employee")
@Tag(name = "Employee Operations", description = "APIs for managing employee data")
public class EmployeeController implements IEmployeeController<Employee, EmployeeCreateRequest> {

    private final EmployeeService employeeService;

    @Operation(
            summary = "Get all employees",
            description = "Retrieves a list of all employees. Results are cached for 5 minutes.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Successfully retrieved employee list",
                        content = @Content(schema = @Schema(implementation = Employee.class))),
                @ApiResponse(
                        responseCode = "429",
                        description = "Rate limit exceeded",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "503",
                        description = "External service unavailable",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<List<Employee>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    @Operation(
            summary = "Search employees by name",
            description =
                    "Searches for employees whose name contains the search string (case-insensitive). Results are cached.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Successfully retrieved matching employees",
                        content = @Content(schema = @Schema(implementation = Employee.class))),
                @ApiResponse(
                        responseCode = "429",
                        description = "Rate limit exceeded",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "503",
                        description = "External service unavailable",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(@PathVariable String searchString) {
        return ResponseEntity.ok(employeeService.searchEmployeesByName(searchString));
    }

    @Operation(
            summary = "Get employee by ID",
            description =
                    "Retrieves a specific employee by their unique identifier. Results are cached for 10 minutes.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Successfully retrieved employee",
                        content = @Content(schema = @Schema(implementation = Employee.class))),
                @ApiResponse(
                        responseCode = "404",
                        description = "Employee not found",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "429",
                        description = "Rate limit exceeded",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "503",
                        description = "External service unavailable",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<Employee> getEmployeeById(@PathVariable String id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    @Operation(
            summary = "Get highest salary",
            description = "Returns the highest salary among all employees. Result is cached for 3 minutes.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Successfully retrieved highest salary",
                        content = @Content(schema = @Schema(implementation = Integer.class))),
                @ApiResponse(
                        responseCode = "429",
                        description = "Rate limit exceeded",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "503",
                        description = "External service unavailable",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        return ResponseEntity.ok(employeeService.getHighestSalary());
    }

    @Operation(
            summary = "Get top 10 highest earners",
            description = "Returns the names of the top 10 highest earning employees. Result is cached for 3 minutes.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Successfully retrieved top earners",
                        content = @Content(schema = @Schema(implementation = String.class))),
                @ApiResponse(
                        responseCode = "429",
                        description = "Rate limit exceeded",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "503",
                        description = "External service unavailable",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        return ResponseEntity.ok(employeeService.getTopTenHighestEarningEmployeeNames());
    }

    @Operation(
            summary = "Create new employee",
            description = "Creates a new employee record. This operation invalidates all relevant caches.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "201",
                        description = "Employee successfully created",
                        content = @Content(schema = @Schema(implementation = Employee.class))),
                @ApiResponse(
                        responseCode = "400",
                        description = "Invalid input - validation failed",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "429",
                        description = "Rate limit exceeded",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "503",
                        description = "External service unavailable",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<Employee> createEmployee(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                            description = "Employee details to create",
                            required = true,
                            content = @Content(schema = @Schema(implementation = EmployeeCreateRequest.class)))
                    @RequestBody
                    EmployeeCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.createEmployee(request));
    }

    @Operation(
            summary = "Delete employee",
            description = "Deletes an employee by their ID. This operation invalidates all relevant caches.")
    @ApiResponses(
            value = {
                @ApiResponse(
                        responseCode = "200",
                        description = "Employee successfully deleted",
                        content = @Content(schema = @Schema(implementation = String.class))),
                @ApiResponse(
                        responseCode = "404",
                        description = "Employee not found",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "429",
                        description = "Rate limit exceeded",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "500",
                        description = "Failed to delete employee",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                @ApiResponse(
                        responseCode = "503",
                        description = "External service unavailable",
                        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            })
    public ResponseEntity<String> deleteEmployeeById(
            @Parameter(description = "Unique employee identifier", example = "d005f39a-beb8-4390-afec-fd54e91d94ee")
                    @PathVariable
                    String id) {
        return ResponseEntity.ok(employeeService.deleteEmployeeById(id));
    }
}
