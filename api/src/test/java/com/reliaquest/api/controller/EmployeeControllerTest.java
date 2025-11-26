package com.reliaquest.api.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reliaquest.api.model.request.EmployeeCreateRequest;
import com.reliaquest.api.model.response.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAllEmployees() {
        List<Employee> employees = Arrays.asList(
                new Employee("1", "Alice", 60000, 30, "Dev", "alice@example.com"),
                new Employee("2", "Bob", 70000, 35, "QA", "bob@example.com"));
        when(employeeService.getAllEmployees()).thenReturn(employees);

        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(employees, response.getBody());
        verify(employeeService).getAllEmployees();
    }

    @Test
    void testGetEmployeesByNameSearch() {
        String search = "bob";
        List<Employee> employees =
                Collections.singletonList(new Employee("2", "Bob", 70000, 35, "QA", "bob@example.com"));
        when(employeeService.searchEmployeesByName(search)).thenReturn(employees);

        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch(search);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(employees, response.getBody());
        verify(employeeService).searchEmployeesByName(search);
    }

    @Test
    void testGetEmployeeById() {
        String id = "1";
        Employee employee = new Employee(id, "Alice", 60000, 30, "Dev", "alice@example.com");
        when(employeeService.getEmployeeById(id)).thenReturn(employee);

        ResponseEntity<Employee> response = employeeController.getEmployeeById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(employee, response.getBody());
        verify(employeeService).getEmployeeById(id);
    }

    @Test
    void testGetHighestSalaryOfEmployees() {
        int highestSalary = 90000;
        when(employeeService.getHighestSalary()).thenReturn(highestSalary);

        ResponseEntity<Integer> response = employeeController.getHighestSalaryOfEmployees();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(highestSalary, response.getBody());
        verify(employeeService).getHighestSalary();
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        List<String> topEarners = Arrays.asList("Alice", "Bob", "Charlie");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(topEarners);

        ResponseEntity<List<String>> response = employeeController.getTopTenHighestEarningEmployeeNames();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(topEarners, response.getBody());
        verify(employeeService).getTopTenHighestEarningEmployeeNames();
    }

    @Test
    void testCreateEmployee() {
        EmployeeCreateRequest request = new EmployeeCreateRequest("Dave", 80000, 28, "Dev");
        Employee createdEmployee = new Employee("4", "Dave", 80000, 28, "Dev", "dave@example.com");

        when(employeeService.createEmployee(request)).thenReturn(createdEmployee);

        ResponseEntity<Employee> response = employeeController.createEmployee(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(createdEmployee, response.getBody());
        verify(employeeService).createEmployee(request);
    }

    @Test
    void testDeleteEmployeeById() {
        String id = "5";
        String successMessage = "Employee deleted successfully";

        when(employeeService.deleteEmployeeById(id)).thenReturn(successMessage);

        ResponseEntity<String> response = employeeController.deleteEmployeeById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(successMessage, response.getBody());
        verify(employeeService).deleteEmployeeById(id);
    }
}
