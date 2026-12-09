package dataStructures;

import dataStructures.exceptions.EmptyQueueException;
import dataStructures.exceptions.FullQueueException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QueueInArrayTest {

    private QueueInArray<String> queue;

    @BeforeEach
    void setUp() {
        queue = new QueueInArray<>(3);
    }

    @Test
    void testEmptyAndFullExceptions() {
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
        assertThrows(EmptyQueueException.class, () -> queue.peek());
        assertThrows(EmptyQueueException.class, () -> queue.dequeue());

        queue.enqueue("A");
        queue.enqueue("B");
        queue.enqueue("C");
        assertEquals(3, queue.size());
        assertFalse(queue.isEmpty());
        assertThrows(FullQueueException.class, () -> queue.enqueue("D"));
    }

    @Test
    void testCircularWrapAroundFIFO() {
        queue.enqueue("A");
        queue.enqueue("B");
        assertEquals("A", queue.peek());
        assertEquals("A", queue.dequeue());
        assertEquals(1, queue.size());

        // Dá a volta ao array circular
        queue.enqueue("C");
        queue.enqueue("D");
        assertEquals(3, queue.size());

        assertEquals("B", queue.dequeue());
        assertEquals("C", queue.dequeue());
        assertEquals("D", queue.dequeue());
        assertTrue(queue.isEmpty());
        assertEquals(0, queue.size());
    }
}
