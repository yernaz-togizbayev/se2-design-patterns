package task1.task.validation;

import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import task1.task.exception.TaskValidationException;

/**
 * Utility class for validating task attributes.
 *
 * Besides null, blank and length checks, textual inputs are screened for
 * characters that are typically used in injection attacks (SQL injection,
 * cross-site scripting). The application keeps its data in memory, so these
 * characters are rejected defensively rather than escaped, which keeps the
 * stored values safe for any later use in a database or a web page.
 */
public final class TaskValidator {

    /** Maximum length for a task name. */
    private static final int MAX_NAME_LENGTH = 50;

    /** Maximum length for a task description. */
    private static final int MAX_DESCRIPTION_LENGTH = 1000;

    /** Allowed characters for a task name: letters, digits, space and simple punctuation. */
    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}\\p{N}][\\p{L}\\p{N} .,_\\-!?()]*$");

    /** Characters rejected in any free text (HTML tags, SQL quoting, statement separators). */
    private static final Pattern FORBIDDEN_CHARS = Pattern.compile("[<>\"'`;\\\\]");

    /** Character sequences typical for SQL comments and script injection. */
    private static final Pattern FORBIDDEN_SEQUENCES = Pattern.compile("(--|/\\*|\\*/|javascript:)", Pattern.CASE_INSENSITIVE);

    /** Control characters other than tab, line feed and carriage return. */
    private static final Pattern CONTROL_CHARS = Pattern.compile("[\\p{Cntrl}&&[^\\t\\n\\r]]");

    /**
     * Private default constructor to prevent instantiation.
     */
    private TaskValidator() {}

    /**
     * Validates a task name.
     * @param name The name to validate.
     * @throws TaskValidationException if validation fails.
     */
    public static void validateName(String name) {
        if (name == null) {
            throw new TaskValidationException("Task name cannot be null");
        }

        name = name.trim();

        if (name.isEmpty()) {
            throw new TaskValidationException("Task name cannot be blank");
        }

        if (name.length() > MAX_NAME_LENGTH) {
            throw new TaskValidationException("Task name too long: " + name.length() + " characters, maximum is " + MAX_NAME_LENGTH);
        }

        if (!NAME_PATTERN.matcher(name).matches()) {
            throw new TaskValidationException("Task name contains invalid characters: '" + name + "' (allowed: letters, digits, space and . , _ - ! ? ( ) after the first character)");
        }
    }

    /**
     * Validates a task description.
     * @param description The description to validate.
     * @throws TaskValidationException if validation fails.
     */
    public static void validateDescription(String description) {
        description = description == null ? "" : description.trim();

        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new TaskValidationException("Description too long: " + description.length() + " characters, maximum is " + MAX_DESCRIPTION_LENGTH);
        }

        validateSafeText(description, "Description");
    }

    /**
     * Validates a task due date.
     * @param dueDate The due date to validate.
     * @throws TaskValidationException if validation fails.
     */
    public static void validateDueDate(LocalDate dueDate) {
        if (dueDate == null) {
            throw new TaskValidationException("Due date cannot be null");
        }

        if (dueDate.isBefore(LocalDate.now())) {
            throw new TaskValidationException("Due date cannot be in the past: " + dueDate + " is before today (" + LocalDate.now() + ")");
        }
    }

    /**
     * Rejects text containing characters or sequences commonly used in
     * SQL injection or cross-site scripting attacks.
     * @param text The text to check (must not be null).
     * @param fieldName The field name used in the error message.
     * @throws TaskValidationException if the text contains forbidden content.
     */
    private static void validateSafeText(String text, String fieldName) {
        rejectIfFound(CONTROL_CHARS, text, fieldName, "control character");
        rejectIfFound(FORBIDDEN_CHARS, text, fieldName, "forbidden character");
        rejectIfFound(FORBIDDEN_SEQUENCES, text, fieldName, "forbidden sequence");
    }

    /**
     * Throws if the pattern matches anywhere in the text. The message names the
     * field, what was found and where, so the cause of the rejection is clear.
     * @param pattern The pattern to search for.
     * @param text The text to search (must not be null).
     * @param fieldName The field name used in the error message.
     * @param what A short description of what was found (e.g. "control character or "forbidden sequence").
     * @throws TaskValidationException if the pattern matches.
     */
    private static void rejectIfFound(Pattern pattern, String text, String fieldName, String what) {
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            String found = matcher.group();
            String shown = Character.isISOControl(found.charAt(0)) ? ("code " + (int) found.charAt(0)) : ("'" + found + "'");
            throw new TaskValidationException(fieldName + " contains " + what + " " + shown + " at position " + matcher.start());
        }
    }
}
