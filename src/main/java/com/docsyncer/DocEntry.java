package com.docsyncer;

/**
 * Immutable value object representing a single extracted documentation entry.
 * Holds the Javadoc text for a public class or a public method.
 */
public final class DocEntry {

    /** Distinguishes a class-level entry from a method-level entry. */
    public enum Type { CLASS, METHOD }

    private final Type type;
    private final String className;
    private final String memberName;
    private final String javadoc;

    /**
     * Creates a new DocEntry.
     *
     * @param type       CLASS or METHOD
     * @param className  fully-simple class name (e.g. {@code MyService})
     * @param memberName method signature or empty string for CLASS entries
     * @param javadoc    cleaned Javadoc text (leading * stripped)
     */
    public DocEntry(Type type, String className, String memberName, String javadoc) {
        this.type = type;
        this.className = className;
        this.memberName = memberName;
        this.javadoc = javadoc;
    }

    /** Returns the entry type (CLASS or METHOD). */
    public Type getType() { return type; }

    /** Returns the simple class name this entry belongs to. */
    public String getClassName() { return className; }

    /** Returns the method name/signature, or an empty string for class entries. */
    public String getMemberName() { return memberName; }

    /** Returns the raw Javadoc text with leading asterisks stripped. */
    public String getJavadoc() { return javadoc; }

     /** Prints the raw Javadoc text with leading asterisks stripped. */
    public void printJavadoc() {  
        System.out.println(javadoc);
    }

    @Override
    public String toString() {
        return "DocEntry{type=" + type + ", className='" + className
                + "', memberName='" + memberName + "'}";
    }
}
