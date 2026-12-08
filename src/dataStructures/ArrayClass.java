package dataStructures;

import dataStructures.exceptions.InvalidPositionException;
import dataStructures.exceptions.NoSuchElementException;
import java.io.Serial;

/**
 * Array-based List implementation.
 *
 * @author Bernardo Andrade 68024; Rodrigo Pinheiro 69067
 * @version 1.0
 * @param <E> Generic Element
 *
 * Space complexity: O(n), where n is the capacity of the underlying array.
 */
public class ArrayClass<E> implements List<E> {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final int SIZE = 50;

    private E[] elems;
    private int counter;

    /**
     * Constructs an empty ArrayClass with default capacity.
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @SuppressWarnings("unchecked")
    public ArrayClass() {
        elems = (E[]) new Object[SIZE];
        counter = 0;
    }

    /**
     * Constructs an empty ArrayClass with the specified initial capacity.
     *
     * @param dimension initial array capacity
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @SuppressWarnings("unchecked")
    public ArrayClass(int dimension) {
        elems = (E[]) new Object[Math.max(1, dimension)];
        counter = 0;
    }

    /**
     * Doubles the internal array capacity when full.
     *
     * Time complexity:
     * - Best case: O(n)
     * - Worst case: O(n), where n is the number of elements
     */
    @SuppressWarnings("unchecked")
    private void resize() {
        E[] newElems = (E[]) new Object[elems.length * 2];
        for (int i = 0; i < counter; i++) {
            newElems[i] = elems[i];
        }
        elems = newElems;
    }

    /**
     * Returns true iff the list contains no elements.
     *
     * @return true if empty
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public boolean isEmpty() {
        return counter == 0;
    }

    /**
     * Returns the number of elements in the list.
     *
     * @return number of elements
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public int size() {
        return counter;
    }

    /**
     * Returns an iterator over the elements in the list.
     *
     * @return Iterator of elements
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int idx = 0;

            @Override
            public boolean hasNext() {
                return idx < counter;
            }

            @Override
            public E next() throws NoSuchElementException {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                return elems[idx++];
            }

            @Override
            public void rewind() {
                idx = 0;
            }
        };
    }

    /**
     * Returns the first element of the list.
     *
     * @return first element
     * @throws NoSuchElementException if empty
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public E getFirst() throws NoSuchElementException {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        return elems[0];
    }

    /**
     * Returns the last element of the list.
     *
     * @return last element
     * @throws NoSuchElementException if empty
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public E getLast() throws NoSuchElementException {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        return elems[counter - 1];
    }

    /**
     * Returns the element at the specified position.
     *
     * @param position index of element
     * @return element at position
     * @throws InvalidPositionException if position is out of bounds
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public E get(int position) throws InvalidPositionException {
        if (position < 0 || position >= counter) {
            throw new InvalidPositionException();
        }
        return elems[position];
    }

    /**
     * Returns the index of the first occurrence of the specified element, or -1.
     *
     * @param element element to search for
     * @return index or -1
     *
     * Time complexity:
     * - Best case: O(1) when element is at index 0
     * - Worst case: O(n), where n is the number of elements
     */
    @Override
    public int indexOf(E element) {
        for (int i = 0; i < counter; i++) {
            if (elems[i].equals(element)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Inserts the specified element at the beginning of the list.
     *
     * @param element element to insert
     *
     * Time complexity:
     * - Best case: O(1) when the list is empty
     * - Worst case: O(n), where n is the number of elements
     */
    @Override
    public void addFirst(E element) {
        if (counter == elems.length) {
            resize();
        }
        for (int i = counter; i > 0; i--) {
            elems[i] = elems[i - 1];
        }
        elems[0] = element;
        counter++;
    }

    /**
     * Appends the specified element to the end of the list.
     *
     * @param element element to insert
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(n) when resizing occurs, where n is the number of elements
     */
    @Override
    public void addLast(E element) {
        if (counter == elems.length) {
            resize();
        }
        elems[counter++] = element;
    }

    /**
     * Inserts the specified element at the given position.
     *
     * @param position target index
     * @param element element to insert
     * @throws InvalidPositionException if position is invalid
     *
     * Time complexity:
     * - Best case: O(1) when inserting at the end without resize
     * - Worst case: O(n), where n is the number of elements
     */
    @Override
    public void add(int position, E element) throws InvalidPositionException {
        if (position < 0 || position > counter) {
            throw new InvalidPositionException();
        }
        if (counter == elems.length) {
            resize();
        }
        for (int i = counter; i > position; i--) {
            elems[i] = elems[i - 1];
        }
        elems[position] = element;
        counter++;
    }

    /**
     * Removes and returns the first element of the list.
     *
     * @return removed element
     * @throws NoSuchElementException if empty
     *
     * Time complexity:
     * - Best case: O(1) when size is 1
     * - Worst case: O(n), where n is the number of elements
     */
    @Override
    public E removeFirst() throws NoSuchElementException {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        E removed = elems[0];
        for (int i = 0; i < counter - 1; i++) {
            elems[i] = elems[i + 1];
        }
        elems[--counter] = null;
        return removed;
    }

    /**
     * Removes and returns the last element of the list.
     *
     * @return removed element
     * @throws NoSuchElementException if empty
     *
     * Time complexity:
     * - Best case: O(1)
     * - Worst case: O(1)
     */
    @Override
    public E removeLast() throws NoSuchElementException {
        if (isEmpty()) {
            throw new NoSuchElementException();
        }
        E removed = elems[--counter];
        elems[counter] = null;
        return removed;
    }

    /**
     * Removes and returns the element at the specified position.
     *
     * @param position index to remove
     * @return removed element
     * @throws InvalidPositionException if position is invalid
     *
     * Time complexity:
     * - Best case: O(1) when removing the last element
     * - Worst case: O(n), where n is the number of elements
     */
    @Override
    public E remove(int position) throws InvalidPositionException {
        if (position < 0 || position >= counter) {
            throw new InvalidPositionException();
        }
        E removed = elems[position];
        for (int i = position; i < counter - 1; i++) {
            elems[i] = elems[i + 1];
        }
        elems[--counter] = null;
        return removed;
    }
}
