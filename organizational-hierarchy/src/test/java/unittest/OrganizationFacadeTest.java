package unittest;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import employee.Employee;
import organization.OrganizationFacade;
import search.SearchByPosition;
import search.SearchBySalaryRange;

class OrganizationFacadeTest {
    private OrganizationFacade facade;
    private int mia;
    private int alice;
    private int bob;
    private int carol;

    @BeforeEach
    void setUp() {
        facade = new OrganizationFacade();
        mia = facade.hireEmployee("Mia", "Head of IT", 90000);
        alice = facade.hireEmployee("Alice", "Senior Developer", 60000);
        bob = facade.hireEmployee("Bob", "Developer", 45000);
        carol = facade.hireEmployee("Carol", "HR Manager", 55000);
        facade.createDepartment("IT", mia);
        facade.createDepartment("HR", carol);
        facade.createSubDepartment("IT", "Development", alice);
        facade.addEmployeeToDepartment("Development", bob);
    }

    private static List<String> names(List<Employee> employees) {
        return employees.stream().map(Employee::getName).toList();
    }

    @Test
    void testNullOrganizationThrows() {
        assertThrows(IllegalArgumentException.class, () -> new OrganizationFacade(null));
    }

    @Test
    void testStructure() {
        assertEquals(List.of("IT", "HR"), facade.getDepartmentNames());
        assertEquals(List.of("Development"), facade.getSubDepartmentNames("IT"));
        assertEquals("Alice", facade.getManager("Development").getName());
        assertEquals(List.of("Alice", "Bob"), names(facade.getMembers("Development")));
    }

    @Test
    void testManagersAndMembers() {
        facade.assignManager("Development", bob);
        assertEquals("Bob", facade.getManager("Development").getName());
        facade.removeEmployeeFromDepartment("Development", alice);
        assertEquals(List.of("Bob"), names(facade.getMembers("Development")));
    }

    @Test
    void testReassign() {
        facade.reassignEmployee(bob, "Development", "HR");
        assertEquals(List.of("HR"), facade.getDepartmentNamesOf(bob));
        assertThrows(IllegalStateException.class, () -> facade.reassignEmployee(carol, "HR", "IT"));
    }

    @Test
    void testSharedEmployeeChangesEverywhere() {
        facade.addEmployeeToDepartment("HR", bob);
        facade.changeSalary(bob, 50000);
        facade.changePosition(bob, "Developer and HR Liaison");
        assertEquals(List.of("Development", "HR"), facade.getDepartmentNamesOf(bob));
        
        Employee inHr = facade.getMembers("HR").get(1);
        assertSame(facade.getMembers("Development").get(1), inHr);
        assertEquals(50000, inHr.getSalary());
        assertEquals("Developer and HR Liaison", inHr.getPosition());
    }

    @Test
    void testRemoveEmployeeAndDepartment() {
        facade.removeEmployee(bob);
        assertThrows(IllegalArgumentException.class, () -> facade.getEmployee(bob));
        facade.removeDepartment("Development");
        assertTrue(facade.getSubDepartmentNames("IT").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> facade.getMembers("Development"));
    }

    @Test
    void testSearches() {
        assertEquals(List.of("Alice", "Bob"), names(facade.searchByPosition("developer")));
        assertEquals(List.of("Alice"), names(facade.searchByName("ali")));
        assertEquals(List.of("Alice", "Carol"), names(facade.searchBySalaryRange(55000, 60000)));
        assertEquals("Bob", facade.searchById(bob).orElseThrow().getName());
        assertTrue(facade.searchById(-1).isEmpty());
        assertTrue(facade.searchByName("Zed").isEmpty());
        assertEquals(List.of("Bob"), names(facade.search(new SearchByPosition("developer").and(new SearchBySalaryRange(0, 50000))::test)));
    }

    @Test
    void testSearchFindsNewHireWithoutDepartment() {
        int zoe = facade.hireEmployee("Zoe", "Intern", 20000);
        assertTrue(facade.getDepartmentNamesOf(zoe).isEmpty());
        assertEquals(zoe, facade.searchById(zoe).orElseThrow().getId());
        assertEquals(List.of("Zoe"), names(facade.searchByName("zoe")));
    }

    @Test
    void testSearchInvalidInputThrows() {
        assertThrows(IllegalArgumentException.class, () -> facade.searchByName(""));
        assertThrows(IllegalArgumentException.class, () -> facade.searchBySalaryRange(10, 1));
    }

    @Test
    void testExternalEmployeeJson() {
        JsonObject json = JsonParser.parseString(facade.getExternalEmployee(bob).getEmployeeData()).getAsJsonObject();
        assertEquals(bob, json.get("id").getAsInt());
        assertEquals("Bob", json.get("name").getAsString());
        assertThrows(IllegalArgumentException.class, () -> facade.getExternalEmployee(-1));
    }

    @Test
    void testExportAllEmployeesAsJson() {
        JsonArray array = JsonParser.parseString(facade.exportEmployeesAsJson()).getAsJsonArray();
        assertEquals(4, array.size());
        assertEquals("Mia", array.get(0).getAsJsonObject().get("name").getAsString());
        assertEquals("[]", new OrganizationFacade().exportEmployeesAsJson());
    }

    @Test
    void testDisplayOrganizationPrintsTree() {
        PrintStream original = System.out;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        System.setOut(new PrintStream(out));
        try {
            facade.displayOrganization();
        } finally {
            System.setOut(original);
        }
        assertEquals(facade.describeOrganization(), out.toString());
        assertTrue(out.toString().contains("  Department Development (manager: Alice)"));
    }
}
