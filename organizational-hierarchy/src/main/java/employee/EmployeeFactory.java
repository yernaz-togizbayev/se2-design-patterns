package employee;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Flyweight factory for employees.
 *
 * It creates every employee once and keeps it in a pool keyed by the unique
 * employee ID. Departments ask the factory for an employee and get the shared
 * instance back, so an employee can be a member of several departments without
 * being copied.
 */
public class EmployeeFactory {
    private final Map<Integer, Employee> employees = new LinkedHashMap<>();

    /**
     * Creates a new employee with a new unique ID and adds it to the pool.
     *
     * @param name     The name of the employee.
     * @param position The position of the employee.
     * @param salary   The salary of the employee.
     * @return The new employee.
     * @throws IllegalArgumentException if the employee data is invalid.
     */
    public Employee createEmployee(String name, String position, double salary) {
        Employee employee = new Employee(name, position, salary);
        employees.put(employee.getId(), employee);
        return employee;
    }

    /**
     * Gets the shared employee instance for an ID.
     *
     * @param id The employee ID.
     * @return The employee.
     * @throws IllegalArgumentException if no employee with this ID exists.
     */
    public Employee getEmployee(int id) {
        Employee employee = employees.get(id);
        if (employee == null) {
            throw new IllegalArgumentException("Employee not found: " + id);
        }
        return employee;
    }

    /**
     * Checks whether an employee with the given ID exists.
     * @param id The employee ID.
     * @return true if the employee exists.
     */
    public boolean containsEmployee(int id) {
        return employees.containsKey(id);
    }

    /**
     * Removes an employee from the pool.
     *
     * @param id The employee ID.
     * @return The removed employee.
     * @throws IllegalArgumentException if no employee with this ID exists.
     */
    public Employee removeEmployee(int id) {
        Employee employee = getEmployee(id);
        employees.remove(id);
        return employee;
    }

    /**
     * Gets all employees in the order they were created.
     * @return An unmodifiable list of all employees.
     */
    public List<Employee> getAllEmployees() {
        return Collections.unmodifiableList(new ArrayList<>(employees.values()));
    }
}
