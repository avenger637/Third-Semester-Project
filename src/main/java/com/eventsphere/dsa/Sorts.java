package com.eventsphere.dsa;

import java.util.Comparator;

public final class Sorts {
    private Sorts() { }

    /** Stable merge sort; sorting stays in Java to demonstrate the DSA workflow. */
    public static <T> LinkedList<T> mergeSort(Iterable<T> input, Comparator<T> comparator) {
        LinkedList<T> values = new LinkedList<>();
        for (T value : input) values.add(value);
        Object[] sorted = sort(toArray(values), comparator);
        LinkedList<T> result = new LinkedList<>();
        for (Object value : sorted) {
            @SuppressWarnings("unchecked") T typed = (T) value;
            result.add(typed);
        }
        return result;
    }

    private static <T> Object[] toArray(LinkedList<T> list) {
        Object[] result = new Object[list.size()];
        for (int i = 0; i < result.length; i++) result[i] = list.get(i);
        return result;
    }

    private static <T> Object[] sort(Object[] values, Comparator<T> comparator) {
        if (values.length < 2) return values;
        int middle = values.length / 2;
        Object[] left = java.util.Arrays.copyOfRange(values, 0, middle);
        Object[] right = java.util.Arrays.copyOfRange(values, middle, values.length);
        left = sort(left, comparator);
        right = sort(right, comparator);
        Object[] merged = new Object[values.length];
        int a = 0, b = 0, out = 0;
        while (a < left.length && b < right.length) {
            @SuppressWarnings("unchecked") T l = (T) left[a];
            @SuppressWarnings("unchecked") T r = (T) right[b];
            merged[out++] = comparator.compare(l, r) <= 0 ? left[a++] : right[b++];
        }
        while (a < left.length) merged[out++] = left[a++];
        while (b < right.length) merged[out++] = right[b++];
        return merged;
    }
}
