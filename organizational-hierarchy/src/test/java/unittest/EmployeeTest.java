package unittest;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import employee.Employee;
import employee.EmployeeFactory;

class EmployeeTest {
    private EmployeeFactory factory;

    @BeforeEach
    void setUp() {
        factory = new EmployeeFactory();
    }

    @Test
    void testEmployeeCreation() {
        Employee e = factory.createEmployee("Alice", "Developer", 50000);
        assertEquals("Alice", e.getName());
        assertEquals("Developer", e.getPosition());
        assertEquals(50000, e.getSalary());
    }

    @Test
    void testIdsAreUniqueEvenForIdenticalData() {
        Employee a = factory.createEmployee("Alice", "Developer", 50000);
        Employee b = factory.createEmployee("Alice", "Developer", 50000);
        assertNotEquals(a.getId(), b.getId());
        assertNotSame(a, b);
    }

    @Test
    void testIdsAreUniqueAcrossFactories() {
        Employee a = factory.createEmployee("Alice", "Developer", 50000);
        Employee b = new EmployeeFactory().createEmployee("Bob", "Tester", 40000);
        assertNotEquals(a.getId(), b.getId());
    }

    @Test
    void testZeroSalaryIsAllowed() {
        assertEquals(0, factory.createEmployee("Intern", "Intern", 0).getSalary());
    }

    @Test
    void testInvalidNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> factory.createEmployee(null, "Dev", 1));
        assertThrows(IllegalArgumentException.class, () -> factory.createEmployee("", "Dev", 1));
        assertThrows(IllegalArgumentException.class, () -> factory.createEmployee("   ", "Dev", 1));
    }

    @Test
    void testInvalidPositionThrows() {
        assertThrows(IllegalArgumentException.class, () -> factory.createEmployee("Alice", null, 1));
        assertThrows(IllegalArgumentException.class, () -> factory.createEmployee("Alice", " ", 1));
    }

    @Test
    void testInvalidSalaryThrows() {
        assertThrows(IllegalArgumentException.class, () -> factory.createEmployee("Alice", "Dev", -1));
        assertThrows(IllegalArgumentException.class, () -> factory.createEmployee("Alice", "Dev", Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> factory.createEmployee("Alice", "Dev", Double.POSITIVE_INFINITY));
    }

    @Test
    void testSetters() {
        Employee e = factory.createEmployee("Alice", "Developer", 50000);
        e.setPosition("Senior Developer");
        e.setSalary(60000);
        assertEquals("Senior Developer", e.getPosition());
        assertEquals(60000, e.getSalary());
    }

    @Test
    void testInvalidSettersThrowAndKeepOldValues() {
        Employee e = factory.createEmployee("Alice", "Developer", 50000);
        assertThrows(IllegalArgumentException.class, () -> e.setPosition(""));
        assertThrows(IllegalArgumentException.class, () -> e.setSalary(-5));
        assertEquals("Developer", e.getPosition());
        assertEquals(50000, e.getSalary());
    }

    @Test
    void testDescribeIsIndented() {
        Employee e = factory.createEmployee("Alice", "Developer", 50000);
        String text = e.describe(2);
        assertTrue(text.startsWith("    Employee #" + e.getId() + ": Alice, Developer"));
        assertTrue(text.endsWith(System.lineSeparator()));
    }

    @Test
    void testToStringContainsData() {
        Employee e = factory.createEmployee("Alice", "Developer", 50000);
        assertTrue(e.toString().contains("Alice"));
        assertTrue(e.toString().contains("id=" + e.getId()));
    }
}
