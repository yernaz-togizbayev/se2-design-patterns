package unittest;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import employee.Employee;
import employee.EmployeeAdapter;
import employee.EmployeeFactory;
import employee.ExternalEmployee;

class EmployeeAdapterTest {
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new EmployeeFactory().createEmployee("Alice", "Developer", 50000.5);
    }

    @Test
    void testJsonContainsAllEmployeeData() {
        ExternalEmployee external = new EmployeeAdapter(employee);
        JsonObject json = JsonParser.parseString(external.getEmployeeData()).getAsJsonObject();
        assertEquals(employee.getId(), json.get("id").getAsInt());
        assertEquals("Alice", json.get("name").getAsString());
        assertEquals("Developer", json.get("position").getAsString());
        assertEquals(50000.5, json.get("salary").getAsDouble());
        assertEquals(4, json.size());
    }

    @Test
    void testAdapterReflectsChangesOfAdaptee() {
        ExternalEmployee external = new EmployeeAdapter(employee);
        employee.setSalary(70000);
        JsonObject json = JsonParser.parseString(external.getEmployeeData()).getAsJsonObject();
        assertEquals(70000, json.get("salary").getAsDouble());
    }

    @Test
    void testSpecialCharactersAreEscaped() {
        Employee tricky = new EmployeeFactory().createEmployee("Anna \"Ann\" O'Neil", "R&D \\ QA", 1);
        JsonObject json = JsonParser.parseString(new EmployeeAdapter(tricky).getEmployeeData()).getAsJsonObject();
        assertEquals("Anna \"Ann\" O'Neil", json.get("name").getAsString());
        assertEquals("R&D \\ QA", json.get("position").getAsString());
    }

    @Test
    void testNullAdapteeThrows() {
        assertThrows(NullPointerException.class, () -> new EmployeeAdapter(null));
    }
}
