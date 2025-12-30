package controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import model.Employee;
@RestController
@RequestMapping("/employees")

public class EmployeeController {
	private List<Employee> employees = new ArrayList<>();

    // CREATE
    @PostMapping
    public String addEmployee(@RequestBody Employee emp) {
        emp.setSalary(emp.getSalary()); // auto salaryBand
        employees.add(emp);
        return "Employee added successfully";
    }

    // READ ALL
    @GetMapping
    public List<Employee> getAllEmployees() {
        return employees;
    }

    // READ BY ID
    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable int id) {
        return employees.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElse(null);
    }

    // UPDATE
    @PutMapping("/{id}")
    public String updateEmployee(@PathVariable int id, @RequestBody Employee updatedEmp) {

        for (Employee existingEmp : employees) {

            if (existingEmp.getId() == id) {

                // ❌ Department Lock Rule
                if (!existingEmp.getDepartment().equals(updatedEmp.getDepartment())) {
                    return "Department cannot be changed";
                }

                // ❌ Promotion Rule
                if (!existingEmp.getDesignation().equals(updatedEmp.getDesignation())) {
                    if (updatedEmp.getSalary() <= existingEmp.getSalary()) {
                        return "Salary must be increased to change designation";
                    }
                }

                existingEmp.setName(updatedEmp.getName());
                existingEmp.setDesignation(updatedEmp.getDesignation());
                existingEmp.setSalary(updatedEmp.getSalary()); // recalculates salaryBand

                return "Employee updated successfully";
            }
        }
        return "Employee not found";
    }

    // DELETE
    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable int id) {
        employees.removeIf(emp -> emp.getId() == id);
        return "Employee deleted successfully";
    }
}
