package organization;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

import department.Department;
import employee.Employee;
import employee.EmployeeAdapter;
import employee.ExternalEmployee;
import search.SearchById;
import search.SearchByName;
import search.SearchByPosition;
import search.SearchBySalaryRange;
import search.SearchStrategy;

/**
 * Facade for the organizational hierarchy system.
 *
 * Clients (for example an HR portal or a REST controller) work with department
 * names and employee IDs only. They don't need to know about departments as
 * composites, the employee factory, the search strategies or the JSON adapter.
 */
public class OrganizationFacade {
    private final Organization organization;

    /**
     * Creates a facade for a new, empty organization.
     */
    public OrganizationFacade() {
        this(new Organization());
    }

    /**
     * Creates a facade for an existing organization.
     * @param organization The organization.
     */
    public OrganizationFacade(Organization organization) {
        if (organization == null) {
            throw new IllegalArgumentException("Organization cannot be null");
        }
        this.organization = organization;
    }

    // ---------
    // Employees
    // ---------

    /**
     * Creates a new employee.
     * @param name     The name.
     * @param position The position.
     * @param salary   The salary.
     * @return The unique ID of the new employee.
     */
    public int hireEmployee(String name, String position, double salary) {
        return organization.hireEmployee(name, position, salary).getId();
    }

    /**
     * Removes an employee from all departments and from the organization.
     * @param employeeId The employee ID.
     */
    public void removeEmployee(int employeeId) {
        organization.removeEmployee(employeeId);
    }

    /**
     * Gets an employee by ID.
     * @param employeeId The employee ID.
     * @return The employee.
     */
    public Employee getEmployee(int employeeId) {
        return organization.getEmployee(employeeId);
    }

    /**
     * Changes the position of an employee in all departments at once.
     * @param employeeId The employee ID.
     * @param position   The new position.
     */
    public void changePosition(int employeeId, String position) {
        organization.getEmployee(employeeId).setPosition(position);
    }

    /**
     * Changes the salary of an employee in all departments at once.
     * @param employeeId The employee ID.
     * @param salary     The new salary.
     */
    public void changeSalary(int employeeId, double salary) {
        organization.getEmployee(employeeId).setSalary(salary);
    }

    // -----------
    // Departments
    // -----------

    /**
     * Creates a top-level department.
     * @param name      The unique department name.
     * @param managerId The ID of the manager.
     */
    public void createDepartment(String name, int managerId) {
        organization.createDepartment(name, managerId);
    }

    /**
     * Creates a sub-department.
     * @param parentName The name of the parent department.
     * @param name       The unique name of the new department.
     * @param managerId  The ID of the manager.
     */
    public void createSubDepartment(String parentName, String name, int managerId) {
        organization.createSubDepartment(parentName, name, managerId);
    }

    /**
     * Removes a department and its sub-departments.
     * @param name The department name.
     */
    public void removeDepartment(String name) {
        organization.removeDepartment(name);
    }

    /**
     * Gets the names of the top-level departments.
     * @return The names.
     */
    public List<String> getDepartmentNames() {
        return names(organization.getDepartments());
    }

    /**
     * Gets the names of the direct sub-departments of a department.
     * @param departmentName The department name.
     * @return The names.
     */
    public List<String> getSubDepartmentNames(String departmentName) {
        return names(organization.getDepartment(departmentName).getSubDepartments());
    }

    // --------------------
    // Managers and members
    // --------------------
    
    /**
     * Makes an employee the manager of a department.
     * @param departmentName The department name.
     * @param employeeId     The employee ID.
     */
    public void assignManager(String departmentName, int employeeId) {
        organization.assignManager(departmentName, employeeId);
    }

    /**
     * Gets the manager of a department.
     * @param departmentName The department name.
     * @return The manager.
     */
    public Employee getManager(String departmentName) {
        return organization.getManager(departmentName);
    }

    /**
     * Gets the direct members of a department, including the manager.
     * @param departmentName The department name.
     * @return The members.
     */
    public List<Employee> getMembers(String departmentName) {
        return organization.getMembers(departmentName);
    }

    /**
     * Adds an employee to a department. The employee keeps their other memberships.
     * @param departmentName The department name.
     * @param employeeId     The employee ID.
     */
    public void addEmployeeToDepartment(String departmentName, int employeeId) {
        organization.addEmployeeToDepartment(departmentName, employeeId);
    }

    /**
     * Removes an employee from a department.
     * @param departmentName The department name.
     * @param employeeId     The employee ID.
     */
    public void removeEmployeeFromDepartment(String departmentName, int employeeId) {
        organization.removeEmployeeFromDepartment(departmentName, employeeId);
    }

    /**
     * Moves an employee from one department to another.
     * @param employeeId The employee ID.
     * @param fromName   The department the employee leaves.
     * @param toName     The department the employee joins.
     */
    public void reassignEmployee(int employeeId, String fromName, String toName) {
        organization.reassignEmployee(employeeId, fromName, toName);
    }

    /**
     * Gets the names of all departments the employee is a direct member of.
     * @param employeeId The employee ID.
     * @return The department names.
     */
    public List<String> getDepartmentNamesOf(int employeeId) {
        return names(organization.getDepartmentsOf(employeeId));
    }

    // ------
    // Search
    // ------
    
    /**
     * Finds employees whose name contains the text, ignoring case.
     * @param text The text.
     * @return The matching employees.
     */
    public List<Employee> searchByName(String text) {
        return search(new SearchByName(text));
    }

    /**
     * Finds the employee with the ID, if they belong to a department.
     * @param employeeId The employee ID.
     * @return The employee, or empty.
     */
    public Optional<Employee> searchById(int employeeId) {
        return search(new SearchById(employeeId)).stream().findFirst();
    }

    /**
     * Finds employees whose position contains the text, ignoring case.
     * @param text The text.
     * @return The matching employees.
     */
    public List<Employee> searchByPosition(String text) {
        return search(new SearchByPosition(text));
    }

    /**
     * Finds employees whose salary lies in the range, both bounds included.
     * @param minSalary The lowest salary.
     * @param maxSalary The highest salary.
     * @return The matching employees.
     */
    public List<Employee> searchBySalaryRange(double minSalary, double maxSalary) {
        return search(new SearchBySalaryRange(minSalary, maxSalary));
    }

    /**
     * Searches with any strategy, for example a combination of the strategies above.
     * @param strategy The search criteria.
     * @return The matching employees.
     */
    public List<Employee> search(SearchStrategy strategy) {
        return organization.searchEmployees(strategy);
    }

    // ----
    // JSON
    // ----
    
    /**
     * Gets an employee in the format agreed with the external system.
     * @param employeeId The employee ID.
     * @return The adapted employee.
     */
    public ExternalEmployee getExternalEmployee(int employeeId) {
        return new EmployeeAdapter(organization.getEmployee(employeeId));
    }

    /**
     * Exports all employees of the organization as a JSON array.
     * @return The JSON string.
     */
    public String exportEmployeesAsJson() {
        JsonArray array = new JsonArray();
        for (Employee employee : organization.getAllEmployees()) {
            array.add(JsonParser.parseString(new EmployeeAdapter(employee).getEmployeeData()));
        }
        return array.toString();
    }

    // -------
    // Display
    // -------
    
    /**
     * Describes the department tree as indented text.
     * @return The description.
     */
    public String describeOrganization() {
        return organization.describe();
    }

    /**
     * Prints the department tree to the console.
     */
    public void displayOrganization() {
        organization.displayOrganization();
    }

    private static List<String> names(List<Department> departments) {
        List<String> names = new ArrayList<>();
        for (Department department : departments) {
            names.add(department.getName());
        }
        return names;
    }
}
