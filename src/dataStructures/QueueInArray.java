package dataStructures;

import dataStructures.exceptions.EmptyQueueException;
import dataStructures.exceptions.FullQueueException;
import java.io.Serial;

/**
 * Bounded circular Array-backed Queue implementation (FIFO).
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.1
 * @param <E> Generic Element
 *
 * Space complexity: O(n), where n is the queue capacity.
 */
public class QueueInArray<E> implements Queue<E> {
    @Serial
    private static final long serialVersionUID = 1L;

    static final int DEFAULTCAPACITY = 1000;
    private final E[] elements;
    private final int capacity;
    private int front;
    private int count;

    /**
     * Constructs an empty queue with default capacity.
     *
     * Time complexity:
     * - Best case: O(n)
     * - Worst case: O(n), where n is the default capacity
     */
    public QueueInArray() {
        this(DEFAULTCAPACITY);
    }

    /**
     * Constructs an empty queue with the specified maximum capacity.
     *
     * @param capacity maximum number of elements
     *
     * Time complexity:
     * - Best case: O(n)
     * - Worst case: O(n), where n is the capacity
     */
    @SuppressWarnings("unchecked")
    public QueueInArray(int capacity) {
        this.capacity = capacity;
        this.elements = (E[]) new Object[Math.max(1, capacity)];
        this.front = 0;
        this.count = 0;
    }

    /**
     * Returns true iff the queue contains no elements.
     *
     * @return true if empty
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public boolean isEmpty() {
        return count == 0;
    }

    /**
     * Returns the number of elements currently in the queue.
     *
     * @return number of elements
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int size() {
        return count;
    }

    /**
     * Inserts the specified element at the rear of the queue.
     *
     * @param element element to enqueue
     * @throws FullQueueException if the queue has reached capacity
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public void enqueue(E element) {
        if (count == capacity) {
            throw new FullQueueException();
        }
        elements[(front + count) % elements.length] = element;
        count++;
    }

    /**
     * Returns the element at the front of the queue without removing it.
     *
     * @return front element
     * @throws EmptyQueueException if the queue is empty
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public E peek() {
        if (isEmpty()) {
            throw new EmptyQueueException();
        }
        return elements[front];
    }

    /**
     * Removes and returns the element at the front of the queue.
     *
     * @return removed front element
     * @throws EmptyQueueException if the queue is empty
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public E dequeue() {
        if (isEmpty()) {
            throw new EmptyQueueException();
        }
        E removed = elements[front];
        elements[front] = null;
        front = (front + 1) % elements.length;
        count--;
        return removed;
    }
}