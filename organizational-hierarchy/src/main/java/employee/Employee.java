package employee;

import organization.OrganizationComponent;

/**
 * Leaf of the Composite pattern: a single employee of the organization.
 *
 * Employees are created only by {@link EmployeeFactory} (the constructor is
 * package-private), so every employee exists exactly once and departments only
 * hold references to it.
 */
public class Employee implements OrganizationComponent {
    private static int nextId = 1;

    private final int id;
    private final String name;
    private String position;
    private double salary;

    /**
     * Creates an employee with a new unique ID.
     *
     * @param name     The name of the employee.
     * @param position The position or job title of the employee.
     * @param salary   The salary of the employee, must not be negative.
     * @throws IllegalArgumentException if name or position is blank or the salary is negative.
     */
    Employee(String name, String position, double salary) {
        this.name = requireText(name, "Employee name");
        this.position = requireText(position, "Employee position");
        this.salary = requireValidSalary(salary);
        this.id = nextId++;
    }

    /**
     * Gets the unique ID of the employee.
     * @return The employee ID.
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the name of the employee.
     * @return The employee name.
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Gets the position or job title of the employee.
     * @return The employee position.
     */
    public String getPosition() {
        return position;
    }

    /**
     * Gets the salary of the employee.
     * @return The employee salary.
     */
    public double getSalary() {
        return salary;
    }

    /**
     * Changes the position of the employee.
     * @param position The new position, must not be blank.
     * @throws IllegalArgumentException if the position is blank.
     */
    public void setPosition(String position) {
        this.position = requireText(position, "Employee position");
    }

    /**
     * Changes the salary of the employee.
     * @param salary The new salary, must not be negative.
     * @throws IllegalArgumentException if the salary is negative.
     */
    public void setSalary(double salary) {
        this.salary = requireValidSalary(salary);
    }

    /**
     * Describes the employee as one indented line.
     * @param depth The nesting depth used for indentation.
     * @return The description.
     */
    @Override
    public String describe(int depth) {
        return "  ".repeat(depth) + "Employee #" + id + ": " + name + ", " + position + ", salary " + salary + System.lineSeparator();
    }

    @Override
    public String toString() {
        return "Employee[id=" + id + ", name=" + name + ", position=" + position + ", salary=" + salary + "]";
    }

    private static String requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " cannot be null or empty");
        }
        return value;
    }

    private static double requireValidSalary(double salary) {
        if (salary < 0 || Double.isNaN(salary) || Double.isInfinite(salary)) {
            throw new IllegalArgumentException("Salary must be a finite value >= 0: " + salary);
        }
        return salary;
    }
}
