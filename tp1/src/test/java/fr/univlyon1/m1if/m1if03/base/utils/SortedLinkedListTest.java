package fr.univlyon1.m1if.m1if03.base.utils;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SortedLinkedListTest {
    private static SortedLinkedList<String> list;

    @BeforeAll
    static void init() {
        list = new SortedLinkedList<>();
    }

    @Test
    void testAddOrdered() {
        list.addOrdered("a");
        list.addOrdered("toto");
        list.addOrdered("a");
        list.addOrdered("123");

        // Check that "a" was not added twice
        assertEquals(3, list.size());

        assertEquals("123", list.get(0));
        assertEquals("a", list.get(1));
        assertEquals("toto", list.get(2));
    }

    @Test
    void testContainsOrdered() {

        list.addOrdered("toto");
        list.addOrdered("a");
        list.addOrdered("a");
        list.addOrdered("123");

        assertFalse(list.containsOrdered(";kjjh"));
        assertFalse(list.containsOrdered("0"));

        assertTrue(list.containsOrdered("toto"));
        assertTrue(list.containsOrdered("123"));
        assertTrue(list.containsOrdered("a"));
    }
}