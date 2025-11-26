package com.reliaquest.api.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.RateLimitException;
import com.reliaquest.api.model.request.EmployeeCreateRequest;
import com.reliaquest.api.model.response.ApiResponse;
import com.reliaquest.api.model.response.Employee;
import com.reliaquest.api.service.impl.EmployeeServiceImpl;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Path;
import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

class EmployeeServiceImplTest {

    private static final String BASE_URL = "http://mock-server/api/employees";

    @Mock
    private WebClient webClient;

    @SuppressWarnings("rawtypes")
    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @SuppressWarnings("rawtypes")
    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private Validator validator;

    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        employeeService = new EmployeeServiceImpl(webClient, validator);
        employeeService.mockServerUrl = BASE_URL;
        employeeService.maxRetryAttempts = 1;
        employeeService.backoffSeconds = 1;
    }

    @SuppressWarnings("unchecked")
    private void mockWebClientGet(Object body) {
        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn((WebClient.RequestHeadersSpec<?>) requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(body));
    }

    @SuppressWarnings("unchecked")
    private void mockWebClientGetEmptyResponse() {
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.empty());
        // Removed retryWhen mock here
    }

    @SuppressWarnings("unchecked")
    private void mockWebClientPost(Object body) {
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(body));
    }

    @Test
    void testGetAllEmployees_success() {
        List<Employee> employees = List.of(new Employee("1", "John Doe", 50000, 30, "Dev", "john@example.com"));
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(employees, "Success");
        mockWebClientGet(apiResponse);

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).employeeName());
    }

    @Test
    void testGetAllEmployees_emptyList() {
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(Collections.emptyList(), "Success");
        mockWebClientGet(apiResponse);

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllEmployees_nullResponse() {
        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn((WebClient.RequestHeadersSpec<?>) requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.empty());

        List<Employee> result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetAllEmployees_rateLimitException() {
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
                .thenReturn(Mono.error(WebClientResponseException.create(429, "Too Many Requests", null, null, null)));

        assertThrows(RateLimitException.class, () -> employeeService.getAllEmployees());
    }

    @Test
    void testGetEmployeeById_success() {
        String id = "1";
        Employee employee = new Employee(id, "John Doe", 50000, 30, "Dev", "john@example.com");
        ApiResponse<Employee> response = new ApiResponse<>(employee, "Success");
        when(webClient.get()).thenReturn((WebClient.RequestHeadersUriSpec) requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), (Object[]) any()))
                .thenReturn((WebClient.RequestHeadersSpec<?>) requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.just(response));

        Employee result = employeeService.getEmployeeById(id);

        assertNotNull(result);
        assertEquals(id, result.id());
        assertEquals("John Doe", result.employeeName());
    }

    @Test
    void testGetEmployeeById_notFound() {
        String id = "1";

        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), (Object[]) any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        // Mock onStatus to return responseSpec (never null)
        when(responseSpec.onStatus(any(Predicate.class), any(Function.class))).thenReturn(responseSpec);

        // Simulate 404 error by returning error Mono on bodyToMono()
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
                .thenReturn(Mono.error(new EmployeeNotFoundException("Employee not found")));

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(id));
    }

    @Test
    void testGetEmployeeById_rateLimit() {
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), (Object[]) any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
                .thenReturn(Mono.error(new WebClientResponseException(429, "Too Many Requests", null, null, null)));

        assertThrows(RateLimitException.class, () -> employeeService.getEmployeeById("1"));
    }

    @Test
    void testSearchEmployeesByName_found() {
        List<Employee> employees = List.of(
                new Employee("1", "John Doe", 50000, 30, "Dev", "john@example.com"),
                new Employee("2", "Jane Smith", 60000, 28, "Dev", "jane@example.com"));
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(employees, "Success");
        mockWebClientGet(apiResponse);

        List<Employee> results = employeeService.searchEmployeesByName("john");

        assertEquals(1, results.size());
        assertEquals("John Doe", results.get(0).employeeName());
    }

    @Test
    void testSearchEmployeesByName_notFound() {
        List<Employee> employees = List.of(new Employee("1", "John Doe", 50000, 30, "Dev", "john@example.com"));
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(employees, "Success");
        mockWebClientGet(apiResponse);

        List<Employee> results = employeeService.searchEmployeesByName("nonexistent");

        assertTrue(results.isEmpty());
    }

    @Test
    void testGetHighestSalary_success() {
        List<Employee> employees = List.of(
                new Employee("1", "John Doe", 50000, 30, "Dev", "john@example.com"),
                new Employee("2", "Jane Smith", 60000, 28, "Dev", "jane@example.com"));
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(employees, "Success");
        mockWebClientGet(apiResponse);

        Integer highestSalary = employeeService.getHighestSalary();

        assertEquals(60000, highestSalary);
    }

    @Test
    void testGetHighestSalary_noEmployees() {
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(Collections.emptyList(), "Success");
        mockWebClientGet(apiResponse);

        Integer highestSalary = employeeService.getHighestSalary();

        assertEquals(0, highestSalary);
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames_success() {
        List<Employee> employees = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            employees.add(
                    new Employee(String.valueOf(i), "Emp" + i, 1000 + i * 100, 25, "Dev", "emp" + i + "@example.com"));
        }
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(employees, "Success");
        mockWebClientGet(apiResponse);

        List<String> topEarners = employeeService.getTopTenHighestEarningEmployeeNames();

        assertEquals(10, topEarners.size());
        assertEquals("Emp15", topEarners.get(0));
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames_noEmployees() {
        ApiResponse<List<Employee>> apiResponse = new ApiResponse<>(Collections.emptyList(), "Success");
        mockWebClientGet(apiResponse);

        List<String> topEarners = employeeService.getTopTenHighestEarningEmployeeNames();

        assertTrue(topEarners.isEmpty());
    }

    @Test
    void testCreateEmployee_success() {
        EmployeeCreateRequest request = new EmployeeCreateRequest("John Doe", 50000, 30, "Dev");
        Employee createdEmployee = new Employee("1", "John Doe", 50000, 30, "Dev", "john@example.com");
        ApiResponse<Employee> response = new ApiResponse<>(createdEmployee, "Success");
        when(validator.validate(request)).thenReturn(Collections.emptySet());
        mockWebClientPost(response);
        Employee result = employeeService.createEmployee(request);

        assertNotNull(result);
        assertEquals("John Doe", result.employeeName());
    }

    @Test
    void testCreateEmployee_validationError() {
        EmployeeCreateRequest request = new EmployeeCreateRequest(null, null, null, null);

        ConstraintViolation<EmployeeCreateRequest> violation = mock(ConstraintViolation.class);
        Path mockPath = mock(Path.class);
        when(mockPath.toString()).thenReturn("name");
        when(violation.getPropertyPath()).thenReturn(mockPath);
        when(violation.getMessage()).thenReturn("must not be null");
        Set<ConstraintViolation<EmployeeCreateRequest>> violations = Set.of(violation);

        when(validator.validate(request)).thenReturn(violations);

        IllegalArgumentException ex =
                assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee(request));
        assertTrue(ex.getMessage().contains("name"));
    }

    @Test
    void testCreateEmployee_nullResponse() {
        EmployeeCreateRequest request = new EmployeeCreateRequest("John Doe", 50000, 30, "Dev");

        when(validator.validate(request)).thenReturn(Collections.emptySet());

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.onStatus(any(), any())).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class))).thenReturn(Mono.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> employeeService.createEmployee(request));
        assertEquals("Failed to create employee", ex.getMessage());
    }
}
