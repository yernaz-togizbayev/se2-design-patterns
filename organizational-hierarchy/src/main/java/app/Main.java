package app;

import organization.OrganizationFacade;
import search.SearchByPosition;
import search.SearchBySalaryRange;
import search.SearchStrategy;

/**
 * Small demo of the organizational hierarchy system through its facade.
 */
public class Main {
    public static void main(String[] args) {
        OrganizationFacade org = new OrganizationFacade();

        int alice = org.hireEmployee("Alice", "CTO", 120000);
        int bob = org.hireEmployee("Bob", "Backend Developer", 65000);
        int carol = org.hireEmployee("Carol", "HR Manager", 70000);
        int dave = org.hireEmployee("Dave", "Frontend Developer", 60000);
        int erin = org.hireEmployee("Erin", "Team Lead Platform", 85000);

        org.createDepartment("IT", alice);
        org.createDepartment("HR", carol);
        org.createSubDepartment("IT", "Platform", erin);
        org.addEmployeeToDepartment("IT", bob);
        org.addEmployeeToDepartment("Platform", dave);

        // Bob is in two departments, but there is only one Bob object.
        org.addEmployeeToDepartment("HR", bob);

        System.out.println("== Organization");
        org.displayOrganization();

        System.out.println("== Bob's departments: " + org.getDepartmentNamesOf(bob));
        org.reassignEmployee(bob, "HR", "Platform");
        System.out.println("== After moving Bob from HR to Platform: " + org.getDepartmentNamesOf(bob));

        System.out.println("== Manager of IT: " + org.getManager("IT").getName());
        System.out.println("== Members of Platform: " + org.getMembers("Platform"));

        System.out.println("== Developers: " + org.searchByPosition("developer"));
        SearchStrategy wellPaidDevelopers = new SearchByPosition("developer").and(new SearchBySalaryRange(62000, 200000))::test;
        System.out.println("== Developers earning at least 62000: " + org.search(wellPaidDevelopers));

        System.out.println("== Bob as JSON: " + org.getExternalEmployee(bob).getEmployeeData());
        System.out.println("== All employees as JSON: " + org.exportEmployeesAsJson());
    }
}
