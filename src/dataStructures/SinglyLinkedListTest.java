package dataStructures;

import dataStructures.exceptions.InvalidPositionException;
import dataStructures.exceptions.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class SinglyLinkedListTest {

    private SinglyLinkedList<String> list;

    @BeforeEach
    void setUp() {
        list = new SinglyLinkedList<>();
    }

    private <E> void assertListInvariants(SinglyLinkedList<E> target) {
        assertEquals(target.size() == 0, target.isEmpty());
        if (target.isEmpty()) {
            assertNull(target.head);
            assertNull(target.tail);
        } else {
            assertNotNull(target.head);
            assertNotNull(target.tail);
            assertNull(target.tail.getNext());
        }

        int count = 0;
        Iterator<E> it = target.iterator();
        while (it.hasNext()) {
            assertEquals(target.get(count), it.next());
            count++;
        }
        assertEquals(target.size(), count);
    }

    @Test
    void testEmptyList() {
        assertListInvariants(list);
        assertEquals(-1, list.indexOf("A"));
        assertFalse(list.iterator().hasNext());
        assertThrows(NoSuchElementException.class, () -> list.getFirst());
        assertThrows(NoSuchElementException.class, () -> list.getLast());
        assertThrows(NoSuchElementException.class, () -> list.removeFirst());
        assertThrows(NoSuchElementException.class, () -> list.removeLast());
        assertThrows(InvalidPositionException.class, () -> list.get(0));
        assertThrows(InvalidPositionException.class, () -> list.remove(0));
        assertThrows(InvalidPositionException.class, () -> list.add(1, "A"));
    }

    @Test
    void testAddOperationsAndAccess() {
        list.addLast("B");
        list.addFirst("A");
        list.addLast("D");
        list.add(2, "C");
        list.add(0, "START");
        list.add(list.size(), "END");

        assertEquals(6, list.size());
        assertEquals("START", list.getFirst());
        assertEquals("END", list.getLast());
        assertEquals("C", list.get(3));
        assertEquals(2, list.indexOf("B"));
        assertEquals(-1, list.indexOf("MISSING"));
        assertListInvariants(list);
    }

    @Test
    void testRemoveOperations() {
        list.addLast("A");
        list.addLast("B");
        list.addLast("C");
        list.addLast("D");

        assertEquals("B", list.remove(1));
        assertListInvariants(list);

        assertEquals("A", list.removeFirst());
        assertListInvariants(list);

        assertEquals("D", list.removeLast());
        assertEquals(1, list.size());
        assertEquals("C", list.getFirst());
        assertEquals("C", list.getLast());
        assertListInvariants(list);

        assertEquals("C", list.removeLast());
        assertListInvariants(list);
    }

    @Test
    void testIteratorRewindAndSerialization() throws IOException, ClassNotFoundException {
        list.addLast("1");
        list.addLast("2");
        list.addLast("3");

        Iterator<String> it = list.iterator();
        assertEquals("1", it.next());
        it.rewind();
        assertEquals("1", it.next());

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(list);
        }

        @SuppressWarnings("unchecked")
        SinglyLinkedList<String> restored = (SinglyLinkedList<String>)
                new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray())).readObject();

        assertListInvariants(restored);
        assertEquals(3, restored.size());
    }
}
