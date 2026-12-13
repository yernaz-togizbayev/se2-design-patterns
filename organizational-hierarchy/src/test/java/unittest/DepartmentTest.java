package unittest;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import department.Department;
import employee.Employee;
import employee.EmployeeFactory;
import organization.OrganizationComponent;

/**
 * Tasks 1 and 2: department membership, managers and the composite hierarchy.
 */
class DepartmentTest {
    private EmployeeFactory factory;
    private Employee manager;
    private Employee alice;
    private Employee bob;
    private Department it;

    @BeforeEach
    void setUp() {
        factory = new EmployeeFactory();
        manager = factory.createEmployee("Mia", "Head of IT", 90000);
        alice = factory.createEmployee("Alice", "Developer", 50000);
        bob = factory.createEmployee("Bob", "Tester", 40000);
        it = new Department("IT", manager);
    }

    // ------------------------------------------------------------ task 1

    @Test
    void testNewDepartmentHasManagerAsMember() {
        assertEquals("IT", it.getName());
        assertSame(manager, it.getManager());
        assertEquals(List.of(manager), it.getMembers());
    }

    @Test
    void testDepartmentWithoutManagerThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Department("IT", null));
    }

    @Test
    void testInvalidNameThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Department(null, manager));
        assertThrows(IllegalArgumentException.class, () -> new Department(" ", manager));
    }

    @Test
    void testAddAndRemoveEmployee() {
        it.addEmployee(alice);
        it.addEmployee(bob);
        assertEquals(List.of(manager, alice, bob), it.getMembers());
        it.removeEmployee(alice);
        assertEquals(List.of(manager, bob), it.getMembers());
        assertFalse(it.hasMember(alice));
    }

    @Test
    void testAddNullOrDuplicateEmployeeThrows() {
        it.addEmployee(alice);
        assertThrows(IllegalArgumentException.class, () -> it.addEmployee(null));
        assertThrows(IllegalArgumentException.class, () -> it.addEmployee(alice));
        assertEquals(List.of(manager, alice), it.getMembers());
    }

    @Test
    void testRemoveNonMemberThrows() {
        assertThrows(IllegalArgumentException.class, () -> it.removeEmployee(alice));
    }

    @Test
    void testManagerCannotBeRemoved() {
        assertThrows(IllegalStateException.class, () -> it.removeEmployee(manager));
        assertSame(manager, it.getManager());
    }

    @Test
    void testChangeManager() {
        it.addEmployee(alice);
        it.setManager(alice);
        assertSame(alice, it.getManager());
        assertEquals(List.of(manager, alice), it.getMembers());

        it.setManager(bob);
        assertSame(bob, it.getManager());
        assertTrue(it.hasMember(bob));

        it.removeEmployee(manager);
        assertFalse(it.hasMember(manager));
    }

    @Test
    void testSetNullManagerThrows() {
        assertThrows(IllegalArgumentException.class, () -> it.setManager(null));
        assertSame(manager, it.getManager());
    }

    @Test
    void testMembersAreUnmodifiable() {
        assertThrows(UnsupportedOperationException.class, () -> it.getMembers().add(alice));
        assertThrows(UnsupportedOperationException.class, () -> it.getComponents().clear());
    }

    // ------------------------------------------------------------ task 2

    @Test
    void testSubDepartments() {
        Department dev = new Department("Development", alice);
        it.addSubDepartment(dev);
        assertEquals(List.of(dev), it.getSubDepartments());
        assertEquals(List.of(manager), it.getMembers());
        assertTrue(it.containsDepartment(dev));
        assertSame(dev, it.findDepartment("Development").orElseThrow());
        assertSame(it, it.findDepartment("IT").orElseThrow());
        assertTrue(it.findDepartment("Unknown").isEmpty());
    }

    @Test
    void testDeeplyNestedDepartments() {
        Department dev = new Department("Development", alice);
        Department qa = new Department("QA", bob);
        it.addSubDepartment(dev);
        dev.addSubDepartment(qa);
        assertTrue(it.containsDepartment(qa));
        assertSame(qa, it.findDepartment("QA").orElseThrow());
    }

    @Test
    void testRemoveSubDepartment() {
        Department dev = new Department("Development", alice);
        it.addSubDepartment(dev);
        it.removeSubDepartment(dev);
        assertTrue(it.getSubDepartments().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> it.removeSubDepartment(dev));
    }

    @Test
    void testInvalidSubDepartmentsThrow() {
        Department dev = new Department("Development", alice);
        it.addSubDepartment(dev);
        assertThrows(IllegalArgumentException.class, () -> it.addSubDepartment(null));
        assertThrows(IllegalArgumentException.class, () -> it.addSubDepartment(it));
        assertThrows(IllegalArgumentException.class, () -> dev.addSubDepartment(it));
        assertThrows(IllegalArgumentException.class, () -> it.addSubDepartment(new Department("Development", bob)));
    }

    @Test
    void testCompositeTreatsEmployeesAndDepartmentsUniformly() {
        Department dev = new Department("Development", alice);
        OrganizationComponent asComponent = dev;
        it.addComponent(bob);
        it.addComponent(asComponent);
        assertEquals(List.of(manager, bob, dev), it.getComponents());

        it.removeComponent(bob);
        it.removeComponent(dev);
        assertEquals(List.of(manager), it.getComponents());
        assertThrows(IllegalArgumentException.class, () -> it.addComponent(null));
        assertThrows(IllegalArgumentException.class, () -> it.removeComponent(null));
    }

    @Test
    void testDescribeShowsTree() {
        Department dev = new Department("Development", alice);
        it.addSubDepartment(dev);
        String newLine = System.lineSeparator();
        String expected = "Department IT (manager: Mia)" + newLine
                + "  " + manager.describe(0)
                + "  Department Development (manager: Alice)" + newLine
                + "    " + alice.describe(0);
        assertEquals(expected, it.describe(0));
    }

    @Test
    void testSharedEmployeeIsFoundOnceInSearch() {
        Department dev = new Department("Development", alice);
        it.addSubDepartment(dev);
        it.addEmployee(alice);
        List<Employee> result = it.searchEmployees(e -> e.getName().equals("Alice"));
        assertEquals(List.of(alice), result);
    }
}
