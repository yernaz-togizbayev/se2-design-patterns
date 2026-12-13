package employee;

import java.util.Objects;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

/**
 * Object Adapter: makes an {@link Employee} usable through the agreed
 * {@link ExternalEmployee} interface by converting it to JSON with Gson.
 */
public class EmployeeAdapter implements ExternalEmployee {
    private static final Gson GSON = new Gson();

    private final Employee employee;

    /**
     * Wraps an employee.
     *
     * @param employee The employee to adapt, must not be null.
     * @throws NullPointerException if the employee is null.
     */
    public EmployeeAdapter(Employee employee) {
        this.employee = Objects.requireNonNull(employee, "Employee cannot be null");
    }

    /**
     * Gets all employee data as a JSON object with the fields
     * {@code id}, {@code name}, {@code position} and {@code salary}.
     *
     * @return The employee data as a JSON string.
     */
    @Override
    public String getEmployeeData() {
        JsonObject json = new JsonObject();
        json.addProperty("id", employee.getId());
        json.addProperty("name", employee.getName());
        json.addProperty("position", employee.getPosition());
        json.addProperty("salary", employee.getSalary());
        return GSON.toJson(json);
    }
}
