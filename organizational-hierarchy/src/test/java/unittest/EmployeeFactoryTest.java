package unittest;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import department.Department;
import employee.Employee;
import employee.EmployeeFactory;

/**
 * Task 3: the factory keeps exactly one instance per employee, so the same
 * object can be placed in several departments without being copied.
 */
class EmployeeFactoryTest {
    private EmployeeFactory factory;

    @BeforeEach
    void setUp() {
        factory = new EmployeeFactory();
    }

    @Test
    void testGetEmployeeReturnsSameInstance() {
        Employee created = factory.createEmployee("Alice", "Developer", 50000);
        assertSame(created, factory.getEmployee(created.getId()));
        assertSame(factory.getEmployee(created.getId()), factory.getEmployee(created.getId()));
    }

    @Test
    void testSameEmployeeInTwoDepartmentsIsNotCopied() {
        Employee manager = factory.createEmployee("Boss", "Manager", 90000);
        Employee shared = factory.createEmployee("Alice", "Developer", 50000);
        Department it = new Department("IT", manager);
        Department research = new Department("Research", manager);
        it.addEmployee(factory.getEmployee(shared.getId()));
        research.addEmployee(factory.getEmployee(shared.getId()));

        shared.setSalary(55000);

        assertSame(it.getMembers().get(1), research.getMembers().get(1));
        assertEquals(55000, it.getMembers().get(1).getSalary());
        assertEquals(55000, research.getMembers().get(1).getSalary());
    }

    @Test
    void testUnknownIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> factory.getEmployee(-1));
    }

    @Test
    void testContainsAndRemove() {
        Employee e = factory.createEmployee("Alice", "Developer", 50000);
        assertTrue(factory.containsEmployee(e.getId()));
        assertSame(e, factory.removeEmployee(e.getId()));
        assertFalse(factory.containsEmployee(e.getId()));
        assertThrows(IllegalArgumentException.class, () -> factory.getEmployee(e.getId()));
    }

    @Test
    void testRemoveUnknownThrows() {
        assertThrows(IllegalArgumentException.class, () -> factory.removeEmployee(-1));
    }

    @Test
    void testGetAllEmployeesKeepsOrderAndIsUnmodifiable() {
        Employee a = factory.createEmployee("Alice", "Developer", 50000);
        Employee b = factory.createEmployee("Bob", "Tester", 40000);
        List<Employee> all = factory.getAllEmployees();
        assertEquals(List.of(a, b), all);
        assertThrows(UnsupportedOperationException.class, () -> all.add(a));
    }

    @Test
    void testInvalidDataIsNotRegistered() {
        assertThrows(IllegalArgumentException.class, () -> factory.createEmployee("", "Dev", 1));
        assertTrue(factory.getAllEmployees().isEmpty());
    }
}
