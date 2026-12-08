package fr.univlyon1.m1if.m1if03.base.utils;
import java.util.LinkedList;
import java.util.ListIterator;

/**
 * Utility class that handles a sorted list of comparable objects.
 * @param <T> the type of the objects contained in the list; must implement the <code>Comparable</code> interface
 */
public class SortedLinkedList<T extends Comparable<T>> extends LinkedList<T> {

    /**
     * Adds an element to the list while keeping it ordered.
     * Doesn't add duplicates.
     * @param value the element to add
     */
    public void addOrdered(T value) {
        ListIterator<T> iterator = listIterator();
        boolean inserted = false;

        // Traverse the list to find the correct position
        while (iterator.hasNext()) {
            T current = iterator.next();

            // Do not allow for duplicates
            if (current.equals(value)) {
                return;
            }

            // If current element is greater or equal, insert before it
            if (current.compareTo(value) > 0) {
                iterator.previous(); // Move cursor back to the position before 'current'
                iterator.add(value); // Insert the new value
                inserted = true;
                break;
            }
        }

        // If not inserted yet, the value is greater than all existing elements
        if (!inserted) {
            add(value);
        }
    }

    /**
     * Overrides the default <code>contains</code> method while taking advantage of order.
     * @param value the element to look for in the list
     * @return <code>true</code> if the list contains the element, <code>false</code> otherwise
     */
    public boolean containsOrdered(T value) {
        // Traverse the list to find the correct position
        for (T current : this) {
            int cmp = current.compareTo(value);
            if (cmp == 0) {
                return true;
            } else if (cmp > 0) {
                return false;
            }
/*
            // Uses primitive types in patterns, requires Java 26.
            switch (current.compareTo(value)) {
                case 0:
                    return true;
                case int i when i > 0:
                    return false;
            }
*/
        }
        // Useless, only there for compilation check
        return false;
    }
}
