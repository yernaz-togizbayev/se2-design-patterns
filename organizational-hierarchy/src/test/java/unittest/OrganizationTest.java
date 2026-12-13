package unittest;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import department.Department;
import employee.Employee;
import organization.Organization;
import search.SearchByName;

class OrganizationTest {
    private Organization org;
    private Employee mia;
    private Employee alice;
    private Employee bob;
    private Employee carol;

    @BeforeEach
    void setUp() {
        org = new Organization();
        mia = org.hireEmployee("Mia", "Head of IT", 90000);
        alice = org.hireEmployee("Alice", "Developer", 50000);
        bob = org.hireEmployee("Bob", "Tester", 40000);
        carol = org.hireEmployee("Carol", "HR Manager", 60000);
        org.createDepartment("IT", mia.getId());
        org.createDepartment("HR", carol.getId());
    }

    @Test
    void testHireAndGetEmployee() {
        assertSame(alice, org.getEmployee(alice.getId()));
        assertEquals(List.of(mia, alice, bob, carol), org.getAllEmployees());
        assertThrows(IllegalArgumentException.class, () -> org.getEmployee(-1));
    }

    @Test
    void testCreateDepartments() {
        assertEquals(List.of("IT", "HR"), org.getDepartments().stream().map(Department::getName).toList());
        assertSame(mia, org.getManager("IT"));
        assertEquals(List.of(mia), org.getMembers("IT"));
    }

    @Test
    void testCreateDepartmentErrors() {
        assertThrows(IllegalArgumentException.class, () -> org.createDepartment("IT", alice.getId()));
        assertThrows(IllegalArgumentException.class, () -> org.createDepartment("Sales", -1));
        assertThrows(IllegalArgumentException.class, () -> org.createDepartment("", alice.getId()));
        assertFalse(org.hasDepartment("Sales"));
    }

    @Test
    void testSubDepartments() {
        org.createSubDepartment("IT", "Development", alice.getId());
        org.createSubDepartment("Development", "QA", bob.getId());
        assertTrue(org.hasDepartment("QA"));
        assertSame(bob, org.getManager("QA"));
        assertEquals(2, org.getDepartments().size());
        assertThrows(IllegalArgumentException.class, () -> org.createSubDepartment("Unknown", "X", bob.getId()));
        assertThrows(IllegalArgumentException.class, () -> org.createSubDepartment("HR", "QA", bob.getId()));
    }

    @Test
    void testRemoveDepartment() {
        org.createSubDepartment("IT", "Development", alice.getId());
        org.createSubDepartment("Development", "QA", bob.getId());
        org.removeDepartment("Development");
        assertFalse(org.hasDepartment("Development"));
        assertFalse(org.hasDepartment("QA"));
        assertTrue(org.hasDepartment("IT"));

        org.removeDepartment("HR");
        assertFalse(org.hasDepartment("HR"));
        assertSame(carol, org.getEmployee(carol.getId()));
        assertThrows(IllegalArgumentException.class, () -> org.removeDepartment("HR"));
    }

    @Test
    void testGetUnknownDepartmentThrows() {
        assertThrows(IllegalArgumentException.class, () -> org.getDepartment("Unknown"));
        assertThrows(IllegalArgumentException.class, () -> org.getMembers("Unknown"));
    }

    @Test
    void testAddAndRemoveMembers() {
        org.addEmployeeToDepartment("IT", alice.getId());
        assertEquals(List.of(mia, alice), org.getMembers("IT"));
        org.removeEmployeeFromDepartment("IT", alice.getId());
        assertEquals(List.of(mia), org.getMembers("IT"));
        assertThrows(IllegalArgumentException.class, () -> org.removeEmployeeFromDepartment("IT", alice.getId()));
        assertThrows(IllegalArgumentException.class, () -> org.addEmployeeToDepartment("IT", -1));
    }

    @Test
    void testAssignManager() {
        org.assignManager("IT", alice.getId());
        assertSame(alice, org.getManager("IT"));
        assertTrue(org.getMembers("IT").contains(alice));
    }

    @Test
    void testEmployeeInSeveralDepartmentsIsShared() {
        org.addEmployeeToDepartment("IT", alice.getId());
        org.addEmployeeToDepartment("HR", alice.getId());
        assertSame(org.getMembers("IT").get(1), org.getMembers("HR").get(1));
        assertEquals(List.of("IT", "HR"), org.getDepartmentsOf(alice.getId()).stream().map(Department::getName).toList());

        alice.setPosition("Lead Developer");
        assertEquals("Lead Developer", org.getMembers("HR").get(1).getPosition());
    }

    @Test
    void testReassignEmployee() {
        org.addEmployeeToDepartment("IT", alice.getId());
        org.reassignEmployee(alice.getId(), "IT", "HR");
        assertFalse(org.getMembers("IT").contains(alice));
        assertTrue(org.getMembers("HR").contains(alice));
    }

    @Test
    void testReassignIntoSubDepartment() {
        org.createSubDepartment("IT", "Development", bob.getId());
        org.addEmployeeToDepartment("HR", alice.getId());
        org.reassignEmployee(alice.getId(), "HR", "Development");
        assertTrue(org.getMembers("Development").contains(alice));
    }

    @Test
    void testReassignErrorsLeaveStateUnchanged() {
        org.addEmployeeToDepartment("IT", alice.getId());
        org.addEmployeeToDepartment("HR", bob.getId());
        org.addEmployeeToDepartment("IT", bob.getId());

        assertThrows(IllegalArgumentException.class, () -> org.reassignEmployee(alice.getId(), "IT", "IT"));
        assertThrows(IllegalArgumentException.class, () -> org.reassignEmployee(alice.getId(), "HR", "IT"));
        assertThrows(IllegalArgumentException.class, () -> org.reassignEmployee(bob.getId(), "IT", "HR"));
        assertThrows(IllegalArgumentException.class, () -> org.reassignEmployee(alice.getId(), "IT", "Unknown"));
        assertThrows(IllegalArgumentException.class, () -> org.reassignEmployee(-1, "IT", "HR"));
        assertThrows(IllegalStateException.class, () -> org.reassignEmployee(mia.getId(), "IT", "HR"));

        assertEquals(List.of(mia, alice, bob), org.getMembers("IT"));
        assertEquals(List.of(carol, bob), org.getMembers("HR"));
    }

    @Test
    void testRemoveEmployeeRemovesAllMemberships() {
        org.addEmployeeToDepartment("IT", alice.getId());
        org.addEmployeeToDepartment("HR", alice.getId());
        org.removeEmployee(alice.getId());
        assertFalse(org.getMembers("IT").contains(alice));
        assertFalse(org.getMembers("HR").contains(alice));
        assertThrows(IllegalArgumentException.class, () -> org.getEmployee(alice.getId()));
    }

    @Test
    void testRemoveManagerThrows() {
        assertThrows(IllegalStateException.class, () -> org.removeEmployee(mia.getId()));
        assertSame(mia, org.getEmployee(mia.getId()));
    }

    @Test
    void testSearchAcrossDepartmentsWithoutDuplicates() {
        org.createSubDepartment("IT", "Development", alice.getId());
        org.addEmployeeToDepartment("HR", alice.getId());
        assertEquals(List.of(alice), org.searchEmployees(new SearchByName("alice")));
        assertEquals(List.of(mia, alice, bob, carol), org.searchEmployees(e -> true));
    }

    @Test
    void testSearchIncludesEmployeesWithoutDepartment() {
        assertTrue(org.getDepartmentsOf(bob.getId()).isEmpty());
        assertEquals(List.of(bob), org.searchEmployees(new SearchByName("Bob")));
        assertThrows(NullPointerException.class, () -> org.searchEmployees(null));
    }

    @Test
    void testDescribe() {
        String text = org.describe();
        assertTrue(text.startsWith("Department IT (manager: Mia)"));
        assertTrue(text.contains("Department HR (manager: Carol)"));
        assertEquals("", new Organization().describe());
    }
}
