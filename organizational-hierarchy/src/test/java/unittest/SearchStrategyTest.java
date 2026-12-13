package unittest;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.function.Predicate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import department.Department;
import employee.Employee;
import employee.EmployeeFactory;
import search.SearchById;
import search.SearchByName;
import search.SearchByPosition;
import search.SearchBySalaryRange;
import search.SearchStrategy;

class SearchStrategyTest {
    private Employee alice;
    private Employee bob;
    private Employee carol;
    private Department it;

    @BeforeEach
    void setUp() {
        EmployeeFactory factory = new EmployeeFactory();
        alice = factory.createEmployee("Alice Smith", "Senior Developer", 70000);
        bob = factory.createEmployee("Bob Jones", "Tester", 40000);
        carol = factory.createEmployee("Carol Smithers", "Developer", 50000);
        it = new Department("IT", alice);
        it.addEmployee(bob);
        Department dev = new Department("Dev", carol);
        it.addSubDepartment(dev);
    }

    @Test
    void testSearchByNameContainsIgnoringCase() {
        assertEquals(List.of(alice, carol), it.searchEmployees(new SearchByName("smith")));
        assertTrue(new SearchByName("ALICE").matches(alice));
        assertFalse(new SearchByName("Zed").matches(alice));
    }

    @Test
    void testSearchById() {
        assertEquals(List.of(bob), it.searchEmployees(new SearchById(bob.getId())));
        assertTrue(it.searchEmployees(new SearchById(-1)).isEmpty());
    }

    @Test
    void testSearchByPositionContains() {
        assertEquals(List.of(alice, carol), it.searchEmployees(new SearchByPosition("developer")));
        assertEquals(List.of(bob), it.searchEmployees(new SearchByPosition("Test")));
    }

    @Test
    void testSearchBySalaryRangeIsInclusive() {
        assertEquals(List.of(bob, carol), it.searchEmployees(new SearchBySalaryRange(40000, 50000)));
        assertEquals(List.of(alice), it.searchEmployees(new SearchBySalaryRange(70000, 70000)));
        assertTrue(it.searchEmployees(new SearchBySalaryRange(0, 39999.99)).isEmpty());
    }

    @Test
    void testSearchFindsEmployeesInSubDepartments() {
        assertEquals(List.of(carol), it.searchEmployees(new SearchByName("Carol")));
    }

    @Test
    void testInvalidSearchTextThrows() {
        assertThrows(IllegalArgumentException.class, () -> new SearchByName(null));
        assertThrows(IllegalArgumentException.class, () -> new SearchByName(" "));
        assertThrows(IllegalArgumentException.class, () -> new SearchByPosition(""));
    }

    @Test
    void testInvalidSalaryRangeThrows() {
        assertThrows(IllegalArgumentException.class, () -> new SearchBySalaryRange(-1, 10));
        assertThrows(IllegalArgumentException.class, () -> new SearchBySalaryRange(10, -1));
        assertThrows(IllegalArgumentException.class, () -> new SearchBySalaryRange(100, 10));
    }

    @Test
    void testNullStrategyThrows() {
        assertThrows(NullPointerException.class, () -> it.searchEmployees(null));
    }

    @Test
    void testStrategiesArePredicatesAndCanBeCombined() {
        Predicate<Employee> developerUnder60k = new SearchByPosition("developer").and(new SearchBySalaryRange(0, 60000));
        assertEquals(List.of(carol), it.searchEmployees(developerUnder60k::test));
        assertEquals(List.of(bob), it.searchEmployees(new SearchByPosition("developer").negate()::test));
    }

    @Test
    void testLambdaAsStrategy() {
        SearchStrategy highEarner = e -> e.getSalary() > 60000;
        assertEquals(List.of(alice), it.searchEmployees(highEarner));
    }
}
