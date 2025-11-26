package com.reliaquest.api.service;

import com.reliaquest.api.model.request.EmployeeCreateRequest;
import com.reliaquest.api.model.response.Employee;
import java.util.List;

public interface EmployeeService {

    List<Employee> getAllEmployees();

    List<Employee> searchEmployeesByName(String searchString);

    Employee getEmployeeById(String id);

    Integer getHighestSalary();

    List<String> getTopTenHighestEarningEmployeeNames();

    Employee createEmployee(EmployeeCreateRequest input);

    String deleteEmployeeById(String id);
}
