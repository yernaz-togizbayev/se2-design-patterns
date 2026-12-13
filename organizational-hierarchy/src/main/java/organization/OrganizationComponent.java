package organization;

/**
 * Component of the Composite pattern. Employees are the leaves and departments
 * are the composites.
 */
public interface OrganizationComponent {
    /**
     * Gets the name of the component.
     * @return The name.
     */
    String getName();

    /**
     * Describes the component, and for a composite all of its children, as indented text.
     * @param depth The nesting depth used for indentation.
     * @return The description.
     */
    String describe(int depth);

    /**
     * Prints the description of the component to the console.
     */
    default void displayInfo() {
        System.out.print(describe(0));
    }
}
