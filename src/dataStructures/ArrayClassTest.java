package dataStructures;

import dataStructures.exceptions.InvalidPositionException;
import dataStructures.exceptions.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArrayClassTest {

    private ArrayClass<Integer> array;

    @BeforeEach
    void setUp() {
        array = new ArrayClass<>(2);
    }

    private <E> void assertArrayInvariants(ArrayClass<E> target) {
        assertEquals(target.size() == 0, target.isEmpty());
        int count = 0;
        Iterator<E> it = target.iterator();
        while (it.hasNext()) {
            assertEquals(target.get(count), it.next());
            count++;
        }
        assertEquals(target.size(), count);
    }

    @Test
    void testEmptyAndExceptions() {
        assertArrayInvariants(array);
        assertEquals(-1, array.indexOf(10));
        assertThrows(NoSuchElementException.class, () -> array.getFirst());
        assertThrows(NoSuchElementException.class, () -> array.getLast());
        assertThrows(NoSuchElementException.class, () -> array.removeFirst());
        assertThrows(NoSuchElementException.class, () -> array.removeLast());
        assertThrows(InvalidPositionException.class, () -> array.get(-1));
        assertThrows(InvalidPositionException.class, () -> array.get(0));
        assertThrows(InvalidPositionException.class, () -> array.add(1, 99));
        assertThrows(InvalidPositionException.class, () -> array.remove(0));
    }

    @Test
    void testInsertionsAndResize() {
        array.addLast(20);
        array.addFirst(10);
        // Força resize além da capacidade inicial 2
        array.addLast(40);
        array.add(2, 30);
        array.add(0, 5);
        array.add(array.size(), 50);

        assertEquals(6, array.size());
        assertEquals(5, array.getFirst());
        assertEquals(50, array.getLast());
        assertEquals(30, array.get(3));
        assertEquals(2, array.indexOf(20));
        assertArrayInvariants(array);
    }

    @Test
    void testRemovalsAndIteratorRewind() {
        for (int i = 1; i <= 5; i++) {
            array.addLast(i * 10);
        }

        assertEquals(30, array.remove(2));
        assertEquals(10, array.removeFirst());
        assertEquals(50, array.removeLast());
        assertEquals(2, array.size());
        assertArrayInvariants(array);

        Iterator<Integer> it = array.iterator();
        assertEquals(20, it.next());
        it.rewind();
        assertEquals(20, it.next());
        assertEquals(40, it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }
}
