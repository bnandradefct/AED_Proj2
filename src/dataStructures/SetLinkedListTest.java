package dataStructures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class SetLinkedListTest {

    private SetLinkedList<String> set;

    @BeforeEach
    void setUp() {
        set = new SetLinkedList<>();
    }

    private <E> void assertSetInvariants(SetLinkedList<E> target) {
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
            E elem = it.next();
            assertTrue(target.contains(elem));
            assertEquals(elem, target.get(elem));
            count++;
        }
        assertEquals(target.size(), count);
    }

    @Test
    void testEmptySet() {
        assertSetInvariants(set);
        assertFalse(set.contains("A"));
        assertNull(set.get("A"));
        assertNull(set.get(null));
        assertNull(set.remove("A"));
        assertNull(set.remove(null));
        assertNull(set.replace("A"));
    }

    @Test
    void testPutNoDuplicatesAndReplace() {
        assertTrue(set.put("A"));
        assertTrue(set.put("B"));
        assertTrue(set.put("C"));
        assertFalse(set.put("B"));
        assertEquals(3, set.size());
        assertSetInvariants(set);

        assertEquals("B", set.replace("B"));
        assertNull(set.replace("Z"));
        assertEquals(3, set.size());
        assertSetInvariants(set);
    }

    @Test
    void testRemoveHeadMiddleTail() {
        set.put("A");
        set.put("B");
        set.put("C");
        set.put("D");

        // Meio
        assertEquals("B", set.remove("B"));
        assertFalse(set.contains("B"));
        assertSetInvariants(set);

        // Cabeça (último inserido: D)
        assertEquals("D", set.remove("D"));
        assertSetInvariants(set);

        // Cauda (primeiro inserido: A)
        assertEquals("A", set.remove("A"));
        assertEquals(1, set.size());
        assertSetInvariants(set);

        // Único elemento restante
        assertEquals("C", set.remove("C"));
        assertTrue(set.isEmpty());
        assertSetInvariants(set);
    }

    @Test
    void testSerialization() throws IOException, ClassNotFoundException {
        set.put("X");
        set.put("Y");
        set.put("Z");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(set);
        }

        @SuppressWarnings("unchecked")
        SetLinkedList<String> restored = (SetLinkedList<String>)
                new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray())).readObject();

        assertSetInvariants(restored);
        assertEquals(3, restored.size());
        assertTrue(restored.contains("X"));
        assertTrue(restored.contains("Y"));
        assertTrue(restored.contains("Z"));
    }
}
