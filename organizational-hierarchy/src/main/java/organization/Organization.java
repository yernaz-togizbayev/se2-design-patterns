package organization;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import department.Department;
import employee.Employee;
import employee.EmployeeFactory;
import search.SearchStrategy;

/**
 * The whole organization: the employee pool and the tree of departments.
 *
 * Department names are unique across the whole organization, so a department
 * can be addressed by name no matter how deeply it is nested.
 */
public class Organization {
    private final EmployeeFactory employeeFactory = new EmployeeFactory();
    private final Map<String, Department> topLevelDepartments = new LinkedHashMap<>();

    // ---------------------------------------------------------------- employees

    /**
     * Creates a new employee who is not yet a member of any department.
     *
     * @param name     The name of the employee.
     * @param position The position of the employee.
     * @param salary   The salary of the employee.
     * @return The new employee.
     */
    public Employee hireEmployee(String name, String position, double salary) {
        return employeeFactory.createEmployee(name, position, salary);
    }

    /**
     * Gets an employee by ID.
     * @param employeeId The employee ID.
     * @return The employee.
     * @throws IllegalArgumentException if the employee does not exist.
     */
    public Employee getEmployee(int employeeId) {
        return employeeFactory.getEmployee(employeeId);
    }

    /**
     * Gets all employees of the organization, whether they belong to a department or not.
     * @return An unmodifiable list of employees.
     */
    public List<Employee> getAllEmployees() {
        return employeeFactory.getAllEmployees();
    }

    /**
     * Removes an employee from all departments and from the organization.
     *
     * @param employeeId The employee ID.
     * @throws IllegalArgumentException if the employee does not exist.
     * @throws IllegalStateException    if the employee still manages a department.
     */
    public void removeEmployee(int employeeId) {
        Employee employee = getEmployee(employeeId);
        List<Department> departments = getDepartmentsOf(employeeId);
        for (Department department : departments) {
            if (department.getManager() == employee) {
                throw new IllegalStateException(employee.getName() + " manages department " + department.getName() + ". Assign another manager first.");
            }
        }
        for (Department department : departments) {
            department.removeEmployee(employee);
        }
        employeeFactory.removeEmployee(employeeId);
    }

    // -------------------------------------------------------------- departments

    /**
     * Creates a top-level department.
     *
     * @param name      The unique department name.
     * @param managerId The ID of the manager.
     * @return The new department.
     * @throws IllegalArgumentException if the name is taken or the manager does not exist.
     */
    public Department createDepartment(String name, int managerId) {
        requireUniqueName(name);
        Department department = new Department(name, getEmployee(managerId));
        topLevelDepartments.put(name, department);
        return department;
    }

    /**
     * Creates a sub-department inside an existing department.
     *
     * @param parentName The name of the parent department.
     * @param name       The unique name of the new department.
     * @param managerId  The ID of the manager.
     * @return The new department.
     * @throws IllegalArgumentException if the parent does not exist, the name is taken or the
     *                                  manager does not exist.
     */
    public Department createSubDepartment(String parentName, String name, int managerId) {
        Department parent = getDepartment(parentName);
        requireUniqueName(name);
        Department department = new Department(name, getEmployee(managerId));
        parent.addSubDepartment(department);
        return department;
    }

    /**
     * Removes a department, together with its sub-departments, wherever it is in the tree.
     * The employees stay in the organization.
     *
     * @param name The department name.
     * @throws IllegalArgumentException if the department does not exist.
     */
    public void removeDepartment(String name) {
        Department department = getDepartment(name);
        if (topLevelDepartments.remove(name) != null) {
            return;
        }
        findParent(department).ifPresent(parent -> parent.removeSubDepartment(department));
    }

    /**
     * Gets a department by name, wherever it is in the tree.
     *
     * @param name The department name.
     * @return The department.
     * @throws IllegalArgumentException if the department does not exist.
     */
    public Department getDepartment(String name) {
        return findDepartment(name).orElseThrow(() -> new IllegalArgumentException("Department not found: " + name));
    }

    /**
     * Checks whether a department with this name exists anywhere in the tree.
     * @param name The department name.
     * @return true if it exists.
     */
    public boolean hasDepartment(String name) {
        return findDepartment(name).isPresent();
    }

    /**
     * Gets the top-level departments in the order they were created.
     * @return An unmodifiable list of departments.
     */
    public List<Department> getDepartments() {
        return Collections.unmodifiableList(new ArrayList<>(topLevelDepartments.values()));
    }

    // ------------------------------------------------------ managers and members

    /**
     * Makes an employee the manager of a department. The employee also becomes a member.
     *
     * @param departmentName The department name.
     * @param employeeId     The ID of the new manager.
     */
    public void assignManager(String departmentName, int employeeId) {
        getDepartment(departmentName).setManager(getEmployee(employeeId));
    }

    /**
     * Gets the manager of a department.
     * @param departmentName The department name.
     * @return The manager.
     */
    public Employee getManager(String departmentName) {
        return getDepartment(departmentName).getManager();
    }

    /**
     * Gets the direct members of a department, including the manager.
     * @param departmentName The department name.
     * @return An unmodifiable list of members.
     */
    public List<Employee> getMembers(String departmentName) {
        return getDepartment(departmentName).getMembers();
    }

    /**
     * Adds an existing employee to a department. The employee object is shared, so an
     * employee can belong to several departments.
     *
     * @param departmentName The department name.
     * @param employeeId     The employee ID.
     */
    public void addEmployeeToDepartment(String departmentName, int employeeId) {
        getDepartment(departmentName).addEmployee(getEmployee(employeeId));
    }

    /**
     * Removes an employee from one department. Other memberships are not affected.
     *
     * @param departmentName The department name.
     * @param employeeId     The employee ID.
     */
    public void removeEmployeeFromDepartment(String departmentName, int employeeId) {
        getDepartment(departmentName).removeEmployee(getEmployee(employeeId));
    }

    /**
     * Moves an employee from one department to another. Either both steps happen or neither.
     *
     * @param employeeId The employee ID.
     * @param fromName   The department the employee leaves.
     * @param toName     The department the employee joins.
     * @throws IllegalArgumentException if a department or the employee does not exist, both
     *                                  departments are the same, the employee is not in the source
     *                                  or already in the target department.
     * @throws IllegalStateException    if the employee manages the source department.
     */
    public void reassignEmployee(int employeeId, String fromName, String toName) {
        Employee employee = getEmployee(employeeId);
        Department from = getDepartment(fromName);
        Department to = getDepartment(toName);
        if (from == to) {
            throw new IllegalArgumentException("Source and target department are the same: " + fromName);
        }
        if (!from.hasMember(employee)) {
            throw new IllegalArgumentException(employee.getName() + " is not a member of department " + fromName);
        }
        if (to.hasMember(employee)) {
            throw new IllegalArgumentException(employee.getName() + " is already a member of department " + toName);
        }
        if (from.getManager() == employee) {
            throw new IllegalStateException(employee.getName() + " manages department " + fromName + ". Assign another manager first.");
        }
        from.removeEmployee(employee);
        to.addEmployee(employee);
    }

    /**
     * Gets every department in which the employee is a direct member.
     * @param employeeId The employee ID.
     * @return The departments, in tree order.
     */
    public List<Department> getDepartmentsOf(int employeeId) {
        Employee employee = getEmployee(employeeId);
        List<Department> result = new ArrayList<>();
        for (Department department : allDepartments()) {
            if (department.hasMember(employee)) {
                result.add(department);
            }
        }
        return result;
    }

    // ------------------------------------------------------------------- search

    /**
     * Searches all employees of the organization, including those without a department.
     * Every employee appears at most once (in hiring order), even if they are a member of
     * several departments, because the factory holds exactly one instance per employee.
     * To search only one department subtree, use {@link Department#searchEmployees}.
     *
     * @param strategy The search criteria.
     * @return The matching employees.
     */
    public List<Employee> searchEmployees(SearchStrategy strategy) {
        Objects.requireNonNull(strategy, "Search strategy cannot be null");
        return employeeFactory.getAllEmployees().stream().filter(strategy).toList();
    }

    // ------------------------------------------------------------------ display

    /**
     * Describes the whole department tree as indented text.
     * @return The description.
     */
    public String describe() {
        StringBuilder text = new StringBuilder();
        for (Department department : topLevelDepartments.values()) {
            text.append(department.describe(0));
        }
        return text.toString();
    }

    /**
     * Prints the whole department tree to the console.
     */
    public void displayOrganization() {
        System.out.print(describe());
    }

    // ------------------------------------------------------------------ helpers

    private Optional<Department> findDepartment(String name) {
        for (Department department : topLevelDepartments.values()) {
            Optional<Department> found = department.findDepartment(name);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    private Optional<Department> findParent(Department child) {
        for (Department department : allDepartments()) {
            if (department.getSubDepartments().contains(child)) {
                return Optional.of(department);
            }
        }
        return Optional.empty();
    }

    private List<Department> allDepartments() {
        List<Department> result = new ArrayList<>();
        for (Department department : topLevelDepartments.values()) {
            collect(department, result);
        }
        return result;
    }

    private static void collect(Department department, List<Department> result) {
        result.add(department);
        for (Department sub : department.getSubDepartments()) {
            collect(sub, result);
        }
    }

    private void requireUniqueName(String name) {
        if (name != null && hasDepartment(name)) {
            throw new IllegalArgumentException("Department already exists: " + name);
        }
    }
}
