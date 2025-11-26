package com.reliaquest.api.service.impl;

import com.reliaquest.api.config.CacheConfig;
import com.reliaquest.api.exception.EmployeeDeletionException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.exception.ExternalServiceException;
import com.reliaquest.api.exception.RateLimitException;
import com.reliaquest.api.model.request.EmployeeCreateRequest;
import com.reliaquest.api.model.request.EmployeeDeleteRequest;
import com.reliaquest.api.model.response.ApiResponse;
import com.reliaquest.api.model.response.Employee;
import com.reliaquest.api.service.EmployeeService;
import jakarta.validation.Validator;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.util.retry.Retry;

@Slf4j
@RequiredArgsConstructor
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final WebClient webClient;
    private final Validator validator;

    @Value("${mock.server.url}")
    public String mockServerUrl;

    @Value("${api.retry.max-attempts:3}")
    public int maxRetryAttempts;

    @Value("${api.retry.backoff-seconds:2}")
    public long backoffSeconds;

    @Override
    @Cacheable(value = CacheConfig.EMPLOYEE_LIST_CACHE, key = "'all'")
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees");

        try {
            ApiResponse<List<Employee>> response = webClient
                    .get()
                    .uri(mockServerUrl)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, this::handleClientError)
                    .onStatus(HttpStatusCode::is5xxServerError, this::handleServerError)
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<List<Employee>>>() {})
                    .retryWhen(createRetrySpec("getAllEmployees"))
                    .block();

            if (response == null || response.data() == null) {
                log.warn("No employees returned from API");
                return List.of();
            }

            log.info("Retrieved {} employees", response.data().size());

            return response.data();
        } catch (WebClientResponseException.TooManyRequests e) {
            log.error("Rate limit exceeded while fetching all employees");
            throw new RateLimitException("Rate limit exceeded. Please try again later.", e);
        } catch (WebClientResponseException e) {
            log.error(
                    "External service error while fetching all employees: {} - {}", e.getStatusCode(), e.getMessage());
            throw new ExternalServiceException(
                    "Failed to fetch employees from external service: " + e.getStatusCode(), e);
        } catch (Exception e) {
            log.error("Unexpected error fetching all employees: {}", e.getMessage(), e);
            throw new ExternalServiceException("Unable to connect to employee service. Please try again later.", e);
        }
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYEE_SEARCH_CACHE, key = "#searchString.toLowerCase()")
    public List<Employee> searchEmployeesByName(String searchString) {
        log.info("Searching employees by name: {}", searchString);
        List<Employee> allEmployees = getAllEmployees();

        List<Employee> filteredEmployees = allEmployees.stream()
                .filter(employee -> employee.employeeName() != null
                        && employee.employeeName().toLowerCase().contains(searchString.toLowerCase()))
                .toList();

        log.info("Found {} employees matching '{}'", filteredEmployees.size(), searchString);
        return filteredEmployees;
    }

    @Override
    @Cacheable(value = CacheConfig.EMPLOYEE_CACHE, key = "#id")
    public Employee getEmployeeById(String id) {
        log.info("Fetching employee with id: {}", id);

        try {
            ApiResponse<Employee> response = webClient
                    .get()
                    .uri(mockServerUrl + "/{id}", id)
                    .retrieve()
                    .onStatus(status -> status.value() == 404, clientResponse -> {
                        log.error("Employee not found with id: {}", id);
                        return Mono.error(new EmployeeNotFoundException(id));
                    })
                    .onStatus(status -> status.value() == 429, clientResponse -> {
                        log.error("Rate limit exceeded for employee id: {}", id);
                        return Mono.error(new RateLimitException("Rate limit exceeded"));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, this::handleServerError)
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<Employee>>() {})
                    .retryWhen(createRetrySpec("getEmployeeById"))
                    .block();

            if (response == null || response.data() == null) {
                log.error("Null response for employee with id: {}", id);
                throw new EmployeeNotFoundException(id);
            }

            log.debug("Response from Server: {}", response);
            log.info("Successfully retrieved employee: {}", response.data().employeeName());
            return response.data();

        } catch (RateLimitException | EmployeeNotFoundException e) {
            throw e;
        } catch (WebClientResponseException e) {
            log.error("Error fetching employee with id {}: {}", id, e.getMessage());
            if (e.getStatusCode().value() == 429) {
                throw new RateLimitException("Rate limit exceeded", e);
            }
            throw new ExternalServiceException("Unable to connect to employee service", e);
        } catch (Exception e) {
            log.error("Unexpected error fetching employee with id {}: {}", id, e.getMessage(), e);
            throw new ExternalServiceException("Unable to connect to employee service", e);
        }
    }

    @Override
    @Cacheable(value = CacheConfig.HIGHEST_SALARY_CACHE, key = "'highest'")
    public Integer getHighestSalary() {
        log.info("Calculating highest salary (cache miss)");

        List<Employee> employees = getAllEmployees();

        if (employees.isEmpty()) {
            log.warn("No employees found to calculate highest salary");
            return 0;
        }

        Integer highestSalary =
                employees.stream().mapToInt(Employee::employeeSalary).max().orElse(0);

        log.info("Highest salary: {}", highestSalary);
        return highestSalary;
    }

    @Override
    @Cacheable(value = CacheConfig.TOP_EARNERS_CACHE, key = "'top10'")
    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Calculating top 10 highest earners (cache miss)");

        List<Employee> employees = getAllEmployees();

        if (employees.isEmpty()) {
            log.warn("No employees found");
            return List.of();
        }

        List<String> topEarners = employees.stream()
                .sorted(Comparator.comparing(Employee::employeeSalary).reversed())
                .limit(10)
                .map(Employee::employeeName)
                .toList();

        log.info("Retrieved {} top earners", topEarners.size());
        return topEarners;
    }

    @Override
    @Caching(
            evict = {
                @CacheEvict(value = CacheConfig.EMPLOYEE_LIST_CACHE, allEntries = true),
                @CacheEvict(value = CacheConfig.EMPLOYEE_SEARCH_CACHE, allEntries = true),
                @CacheEvict(value = CacheConfig.HIGHEST_SALARY_CACHE, allEntries = true),
                @CacheEvict(value = CacheConfig.TOP_EARNERS_CACHE, allEntries = true)
            })
    public Employee createEmployee(EmployeeCreateRequest request) {
        log.info("Creating employee: {}", request.name());

        var violations = validator.validate(request);
        if (!violations.isEmpty()) {
            String errors = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining(", "));
            log.error("Validation failed: {}", errors);
            throw new IllegalArgumentException(errors);
        }

        try {
            ApiResponse<Employee> response = webClient
                    .post()
                    .uri(mockServerUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(status -> status.value() == 429, clientResponse -> {
                        log.error("Rate limit exceeded while creating employee");
                        return Mono.error(new RateLimitException("Rate limit exceeded"));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, this::handleServerError)
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<Employee>>() {})
                    .retryWhen(createRetrySpec("createEmployee"))
                    .block();

            if (response == null || response.data() == null) {
                log.error("Failed to create employee: null response");
                throw new RuntimeException("Failed to create employee");
            }

            log.info(
                    "Successfully created employee with id: {}", response.data().id());
            return response.data();
        } catch (RateLimitException e) {
            throw e;
        } catch (WebClientResponseException e) {
            log.error("Error creating employee: {} - {}", e.getStatusCode(), e.getMessage());
            if (e.getStatusCode().value() == 429) {
                throw new RateLimitException("Rate limit exceeded", e);
            }
            throw new ExternalServiceException("Failed to create employee: " + e.getStatusCode(), e);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error creating employee: {}", e.getMessage(), e);
            throw new ExternalServiceException("Unable to connect to employee service", e);
        }
    }

    @Override
    @Caching(
            evict = {
                @CacheEvict(value = CacheConfig.EMPLOYEE_CACHE, key = "#id"),
                @CacheEvict(value = CacheConfig.EMPLOYEE_LIST_CACHE, allEntries = true),
                @CacheEvict(value = CacheConfig.EMPLOYEE_SEARCH_CACHE, allEntries = true),
                @CacheEvict(value = CacheConfig.HIGHEST_SALARY_CACHE, allEntries = true),
                @CacheEvict(value = CacheConfig.TOP_EARNERS_CACHE, allEntries = true)
            })
    public String deleteEmployeeById(String id) {
        log.info("Deleting employee with id: {}", id);

        Employee employee = getEmployeeById(id);
        EmployeeDeleteRequest deleteRequest = new EmployeeDeleteRequest(employee.employeeName());

        try {
            ApiResponse<Boolean> response = webClient
                    .method(HttpMethod.DELETE)
                    .uri(mockServerUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(deleteRequest)
                    .retrieve()
                    .onStatus(status -> status.value() == 429, clientResponse -> {
                        log.error("Rate limit exceeded while deleting employee");
                        return Mono.error(new RateLimitException("Rate limit exceeded"));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, this::handleServerError)
                    .bodyToMono(new ParameterizedTypeReference<ApiResponse<Boolean>>() {})
                    .retryWhen(createRetrySpec("deleteEmployeeById"))
                    .block();

            if (response == null || !Boolean.TRUE.equals(response.data())) {
                log.error("Failed to delete employee with id: {}", id);
                throw new EmployeeDeletionException(id);
            }

            log.info("Successfully deleted employee: {}", employee.employeeName());
            return employee.employeeName();
        } catch (RateLimitException e) {
            throw e;
        } catch (WebClientResponseException e) {
            log.error("Error deleting employee with id {}: {}", id, e.getMessage());
            if (e.getStatusCode().value() == 429) {
                throw new RateLimitException("Rate limit exceeded", e);
            }
            throw new ExternalServiceException("Unable to connect to employee service", e);
        } catch (Exception e) {
            log.error("Unexpected error deleting employee with id {}: {}", id, e.getMessage(), e);
            throw new ExternalServiceException("Unable to connect to employee service", e);
        }
    }

    private Retry createRetrySpec(String operation) {
        return Retry.backoff(maxRetryAttempts, Duration.ofSeconds(backoffSeconds))
                .filter(throwable -> {
                    if (throwable instanceof WebClientResponseException) {
                        WebClientResponseException ex = (WebClientResponseException) throwable;
                        boolean shouldRetry = ex.getStatusCode().is5xxServerError()
                                && ex.getStatusCode().value() != 429;
                        if (shouldRetry) {
                            log.warn("Retrying {} due to server error: {}", operation, ex.getStatusCode());
                        }
                        return shouldRetry;
                    }
                    return false;
                })
                .doAfterRetry(
                        retrySignal -> log.info("Retry attempt {} for {}", retrySignal.totalRetries() + 1, operation))
                .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> {
                    log.error("Max retry attempts ({}) exhausted for {}", maxRetryAttempts, operation);
                    return retrySignal.failure();
                });
    }

    private Mono<Throwable> handleClientError(
            org.springframework.web.reactive.function.client.ClientResponse response) {
        if (response.statusCode().value() == 429) {
            return Mono.error(new RateLimitException("Rate limit exceeded"));
        }
        return response.createException().map(ex -> (Throwable) ex);
    }

    private Mono<Throwable> handleServerError(
            org.springframework.web.reactive.function.client.ClientResponse response) {
        return response.createException().flatMap(ex -> {
            log.error("Server error: {}", response.statusCode());
            return Mono.error(ex);
        });
    }
}
