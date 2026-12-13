package department;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import employee.Employee;
import organization.OrganizationComponent;
import search.SearchStrategy;

/**
 * Composite of the Composite pattern: a department that contains employees and
 * sub-departments.
 *
 * Every department always has a manager. The manager is also a member of the
 * department and cannot be removed until another manager is assigned.
 * Employees are stored by reference, so the same employee object can be a
 * member of several departments.
 */
public class Department implements OrganizationComponent {
    private final String name;
    private Employee manager;
    private final List<OrganizationComponent> components = new ArrayList<>();

    /**
     * Creates a department. The manager also becomes a member.
     *
     * @param name    The name of the department, must not be blank.
     * @param manager The manager of the department, must not be null.
     * @throws IllegalArgumentException if the name is blank or the manager is null.
     */
    public Department(String name, Employee manager) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Department name cannot be null or empty");
        }
        this.name = name;
        setManager(manager);
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * Gets the manager of the department. Never null.
     * @return The manager.
     */
    public Employee getManager() {
        return manager;
    }

    /**
     * Makes an employee the manager. The employee becomes a member if they are not one yet.
     * The previous manager stays a member.
     *
     * @param manager The new manager, must not be null.
     * @throws IllegalArgumentException if the manager is null.
     */
    public void setManager(Employee manager) {
        if (manager == null) {
            throw new IllegalArgumentException("A department must have a manager");
        }
        if (!hasMember(manager)) {
            components.add(manager);
        }
        this.manager = manager;
    }

    /**
     * Adds an employee as a direct member. The employee object is shared, not copied.
     *
     * @param employee The employee to add.
     * @throws IllegalArgumentException if the employee is null or already a member.
     */
    public void addEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
        if (hasMember(employee)) {
            throw new IllegalArgumentException(
                    employee.getName() + " is already a member of department " + name);
        }
        components.add(employee);
    }

    /**
     * Removes a direct member.
     *
     * @param employee The employee to remove.
     * @throws IllegalArgumentException if the employee is not a member.
     * @throws IllegalStateException    if the employee is the manager.
     */
    public void removeEmployee(Employee employee) {
        if (!hasMember(employee)) {
            throw new IllegalArgumentException(
                    (employee == null ? "null" : employee.getName()) + " is not a member of department " + name);
        }
        if (employee == manager) {
            throw new IllegalStateException("Cannot remove " + employee.getName()
                    + " because they manage department " + name + ". Assign another manager first.");
        }
        components.remove(employee);
    }

    /**
     * Checks whether an employee is a direct member.
     * @param employee The employee.
     * @return true if the employee is a direct member.
     */
    public boolean hasMember(Employee employee) {
        return getMembers().contains(employee);
    }

    /**
     * Gets the direct members of the department, including the manager.
     * @return An unmodifiable list of the members.
     */
    public List<Employee> getMembers() {
        List<Employee> members = new ArrayList<>();
        for (OrganizationComponent component : components) {
            if (component instanceof Employee employee) {
                members.add(employee);
            }
        }
        return Collections.unmodifiableList(members);
    }

    /**
     * Adds a sub-department.
     *
     * @param subDepartment The sub-department.
     * @throws IllegalArgumentException if it is null, this department, already contains this
     *                                  department (cycle), or a direct sub-department has the same name.
     */
    public void addSubDepartment(Department subDepartment) {
        if (subDepartment == null) {
            throw new IllegalArgumentException("Sub-department cannot be null");
        }
        if (subDepartment.containsDepartment(this)) {
            throw new IllegalArgumentException(
                    "Adding " + subDepartment.getName() + " to " + name + " would create a cycle");
        }
        for (Department existing : getSubDepartments()) {
            if (existing.getName().equals(subDepartment.getName())) {
                throw new IllegalArgumentException(
                        "Department " + name + " already has a sub-department " + subDepartment.getName());
            }
        }
        components.add(subDepartment);
    }

    /**
     * Removes a direct sub-department.
     *
     * @param subDepartment The sub-department.
     * @throws IllegalArgumentException if it is not a direct sub-department.
     */
    public void removeSubDepartment(Department subDepartment) {
        if (!getSubDepartments().contains(subDepartment)) {
            throw new IllegalArgumentException((subDepartment == null ? "null" : subDepartment.getName())
                    + " is not a sub-department of " + name);
        }
        components.remove(subDepartment);
    }

    /**
     * Gets the direct sub-departments.
     * @return An unmodifiable list of the sub-departments.
     */
    public List<Department> getSubDepartments() {
        List<Department> subDepartments = new ArrayList<>();
        for (OrganizationComponent component : components) {
            if (component instanceof Department department) {
                subDepartments.add(department);
            }
        }
        return Collections.unmodifiableList(subDepartments);
    }

    /**
     * Adds a child component. This is the generic Composite operation and
     * delegates to {@link #addEmployee} or {@link #addSubDepartment}.
     *
     * @param component The employee or department to add.
     */
    public void addComponent(OrganizationComponent component) {
        switch (component) {
            case Employee employee -> addEmployee(employee);
            case Department department -> addSubDepartment(department);
            case null -> throw new IllegalArgumentException("Component cannot be null");
            default -> throw new IllegalArgumentException("Unsupported component: " + component);
        }
    }

    /**
     * Removes a child component. This is the generic Composite operation and
     * delegates to {@link #removeEmployee} or {@link #removeSubDepartment}.
     *
     * @param component The employee or department to remove.
     */
    public void removeComponent(OrganizationComponent component) {
        switch (component) {
            case Employee employee -> removeEmployee(employee);
            case Department department -> removeSubDepartment(department);
            case null -> throw new IllegalArgumentException("Component cannot be null");
            default -> throw new IllegalArgumentException("Unsupported component: " + component);
        }
    }

    /**
     * Gets all direct children (employees and sub-departments) in insertion order.
     * @return An unmodifiable list of the children.
     */
    public List<OrganizationComponent> getComponents() {
        return Collections.unmodifiableList(components);
    }

    /**
     * Checks whether a department is this department or lies somewhere below it.
     * @param department The department to look for.
     * @return true if it is found.
     */
    public boolean containsDepartment(Department department) {
        if (this == department) {
            return true;
        }
        for (Department sub : getSubDepartments()) {
            if (sub.containsDepartment(department)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds a department by name in this department's subtree, including this department.
     * @param departmentName The name to look for.
     * @return The department, or empty if not found.
     */
    public Optional<Department> findDepartment(String departmentName) {
        if (name.equals(departmentName)) {
            return Optional.of(this);
        }
        for (Department sub : getSubDepartments()) {
            Optional<Department> found = sub.findDepartment(departmentName);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    /**
     * Searches this department and all sub-departments. Every employee appears
     * at most once, even if they are a member of several of these departments.
     *
     * @param strategy The search criteria.
     * @return The matching employees.
     * @throws NullPointerException if the strategy is null.
     */
    public List<Employee> searchEmployees(SearchStrategy strategy) {
        Objects.requireNonNull(strategy, "Search strategy cannot be null");
        List<Employee> result = new ArrayList<>();
        collectMatches(strategy, result);
        return result;
    }

    private void collectMatches(SearchStrategy strategy, List<Employee> result) {
        for (OrganizationComponent component : components) {
            if (component instanceof Employee employee) {
                if (strategy.matches(employee) && !result.contains(employee)) {
                    result.add(employee);
                }
            } else if (component instanceof Department department) {
                department.collectMatches(strategy, result);
            }
        }
    }

    @Override
    public String describe(int depth) {
        StringBuilder text = new StringBuilder();
        text.append("  ".repeat(depth)).append("Department ").append(name)
                .append(" (manager: ").append(manager.getName()).append(')')
                .append(System.lineSeparator());
        for (OrganizationComponent component : components) {
            text.append(component.describe(depth + 1));
        }
        return text.toString();
    }
}
