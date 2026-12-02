package com.eventsphere.dsa;

import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataStructuresTest {
    @Test
    void linkedListMaintainsHeadTailAndSizeAcrossRemovals() {
        LinkedList<Integer> values = new LinkedList<>();
        values.add(2);
        values.add(3);
        values.add(1);

        assertEquals(2, values.removeAt(0));
        assertEquals(3, values.get(0));
        assertEquals(1, values.get(1));
        assertEquals(2, values.size());
    }

    @Test
    void hashTableResizesAndRemovesCollidingKeys() {
        HashTable<Integer, String> values = new HashTable<>();
        for (int i = 0; i < 80; i++) values.put(i, "v" + i);
        assertEquals(80, values.size());
        assertEquals("v37", values.get(37));
        assertEquals("v37", values.remove(37));
        assertNull(values.get(37));
        assertEquals(79, values.size());
    }

    @Test
    void mergeSortOrdersValuesAndQueueIsFifo() {
        LinkedList<Integer> input = new LinkedList<>();
        input.add(4); input.add(1); input.add(3); input.add(1);
        LinkedList<Integer> sorted = Sorts.mergeSort(input, Comparator.naturalOrder());
        assertEquals(List.of(1, 1, 3, 4), List.of(sorted.get(0), sorted.get(1), sorted.get(2), sorted.get(3)));

        Queue<String> queue = new Queue<>();
        queue.enqueue("first"); queue.enqueue("second");
        assertEquals("first", queue.dequeue());
        assertEquals("second", queue.dequeue());
        assertTrue(queue.isEmpty());
    }
}
