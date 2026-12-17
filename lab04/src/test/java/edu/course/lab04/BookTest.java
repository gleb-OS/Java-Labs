package edu.course.lab04;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class BookTest {

    @Test
    void findsValueInHashMapByAnotherBookWithSameIsbn() {
        Map<Book, String> catalog = new HashMap<>();
        Book first = new Book("978-5-001", "Java Basics");
        Book second = new Book("978-5-001", "Java Basics (2nd edition)");

        catalog.put(first, "Shelf A1");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertEquals("Shelf A1", catalog.get(second));
    }

    @Test
    void booksWithDifferentIsbnAreNotEqual() {
        Book first = new Book("978-5-001", "Java Basics");
        Book second = new Book("978-5-002", "Java Basics");

        assertNotEquals(first, second);
        assertFalse(first.equals(null));
        assertFalse(first.equals("978-5-001"));
    }
}