package dataStructures;

import dataStructures.Map.Entry;
import dataStructures.exceptions.EmptyMapException;
import dataStructures.exceptions.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;

import static org.junit.jupiter.api.Assertions.*;

class AVLTreeTest {

    private AVLTree<Integer, String> tree;

    @BeforeEach
    void setUp() {
        tree = new AVLTree<>();
    }

    @SuppressWarnings("unchecked")
    private <K extends Comparable<K>, V> void assertAVLInvariants(AVLTree<K, V> target) {
        assertEquals(target.size() == 0, target.isEmpty());
        if (!target.isEmpty()) {
            assertNull(((BTNode<Entry<K, V>>) target.root).getParent());
        }

        int count = checkNode((AVLNode<Entry<K, V>>) target.root, target.comparator);
        assertEquals(target.size(), count);

        K prevKey = null;
        int iterCount = 0;
        Iterator<Entry<K, V>> it = target.iterator();
        while (it.hasNext()) {
            Entry<K, V> entry = it.next();
            if (prevKey != null) {
                assertTrue(target.comparator.compare(prevKey, entry.key()) < 0);
            }
            prevKey = entry.key();
            iterCount++;
        }
        assertEquals(target.size(), iterCount);
    }

    @SuppressWarnings("unchecked")
    private <K extends Comparable<K>, V> int checkNode(AVLNode<Entry<K, V>> node, Comparator<K> cmp) {
        if (node == null) {
            return 0;
        }
        AVLNode<Entry<K, V>> left = (AVLNode<Entry<K, V>>) node.getLeftChild();
        AVLNode<Entry<K, V>> right = (AVLNode<Entry<K, V>>) node.getRightChild();

        if (left != null) {
            assertSame(node, left.getParent());
            assertTrue(cmp.compare(left.getElement().key(), node.getElement().key()) < 0);
        }
        if (right != null) {
            assertSame(node, right.getParent());
            assertTrue(cmp.compare(right.getElement().key(), node.getElement().key()) > 0);
        }

        int leftH = (left == null) ? -1 : left.getHeight();
        int rightH = (right == null) ? -1 : right.getHeight();
        assertTrue(Math.abs(leftH - rightH) <= 1, "Fator de equilíbrio inválido");
        assertEquals(1 + Math.max(leftH, rightH), node.getHeight(), "Altura em cache incorreta");

        return 1 + checkNode(left, cmp) + checkNode(right, cmp);
    }

    @Test
    void testEmptyTree() {
        assertAVLInvariants(tree);
        assertEquals(-1, tree.getHeight());
        assertNull(tree.get(10));
        assertNull(tree.get(null));
        assertNull(tree.remove(10));
        assertNull(tree.remove(null));
        assertFalse(tree.iterator().hasNext());
        assertThrows(EmptyMapException.class, () -> tree.minEntry());
        assertThrows(EmptyMapException.class, () -> tree.maxEntry());
        assertThrows(NoSuchElementException.class, () -> tree.iterator().next());
    }

    @Test
    void testRotationLL() {
        tree.put(30, "30");
        tree.put(20, "20");
        tree.put(10, "10");
        assertAVLInvariants(tree);
        assertEquals(1, tree.getHeight());
        assertEquals(10, tree.minEntry().key());
        assertEquals(30, tree.maxEntry().key());
    }

    @Test
    void testRotationRR() {
        tree.put(10, "10");
        tree.put(20, "20");
        tree.put(30, "30");
        assertAVLInvariants(tree);
        assertEquals(1, tree.getHeight());
        assertEquals(10, tree.minEntry().key());
        assertEquals(30, tree.maxEntry().key());
    }

    @Test
    void testRotationLR() {
        tree.put(30, "30");
        tree.put(10, "10");
        tree.put(20, "20");
        assertAVLInvariants(tree);
        assertEquals(1, tree.getHeight());
        assertEquals(10, tree.minEntry().key());
        assertEquals(30, tree.maxEntry().key());
    }

    @Test
    void testRotationRL() {
        tree.put(10, "10");
        tree.put(30, "30");
        tree.put(20, "20");
        assertAVLInvariants(tree);
        assertEquals(1, tree.getHeight());
        assertEquals(10, tree.minEntry().key());
        assertEquals(30, tree.maxEntry().key());
    }

    @Test
    void testUpdateAndRemovalsWithRebalance() {
        int[] keys = {50, 25, 75, 10, 35, 60, 90, 5, 15, 30, 40, 55, 70, 80, 95};
        for (int k : keys) {
            assertNull(tree.put(k, "V" + k));
        }
        assertAVLInvariants(tree);

        // Atualizar valor existente
        assertEquals("V35", tree.put(35, "UPDATED"));
        assertEquals("UPDATED", tree.get(35));
        assertEquals(keys.length, tree.size());
        assertAVLInvariants(tree);

        // Remover folha
        assertEquals("V5", tree.remove(5));
        assertAVLInvariants(tree);

        // Remover nó com 1 filho
        assertEquals("V10", tree.remove(10));
        assertAVLInvariants(tree);

        // Remover nó com 2 filhos (raiz)
        assertEquals("V50", tree.remove(50));
        assertNull(tree.get(50));
        assertAVLInvariants(tree);

        // Remover todos os restantes (chaves já removidas devolvem null)
        for (int k : keys) {
            tree.remove(k);
            assertAVLInvariants(tree);
        }
        assertTrue(tree.isEmpty());
    }

    @Test
    void testIteratorsAndCustomComparator() {
        Comparator<Integer> reverseCmp = (a, b) -> Integer.compare(b, a);
        AVLTree<Integer, String> revTree = new AVLTree<>(reverseCmp);
        revTree.put(1, "A");
        revTree.put(2, "B");
        revTree.put(3, "C");
        assertAVLInvariants(revTree);

        Iterator<Integer> keysIt = revTree.keys();
        assertEquals(3, keysIt.next());
        assertEquals(2, keysIt.next());
        keysIt.rewind();
        assertEquals(3, keysIt.next());

        Iterator<String> valsIt = revTree.values();
        assertEquals("C", valsIt.next());
        assertEquals("B", valsIt.next());
        assertEquals("A", valsIt.next());
        assertFalse(valsIt.hasNext());
        assertThrows(NoSuchElementException.class, valsIt::next);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testSerialization() throws IOException, ClassNotFoundException {
        for (int i = 1; i <= 30; i++) {
            tree.put(i, "V" + i);
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(tree);
        }

        AVLTree<Integer, String> restored;
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            restored = (AVLTree<Integer, String>) ois.readObject();
        }

        assertAVLInvariants(restored);
        assertEquals(30, restored.size());
        for (int i = 1; i <= 30; i++) {
            assertEquals("V" + i, restored.get(i));
        }
    }
}
