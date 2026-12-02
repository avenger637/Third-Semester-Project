package com.eventsphere.dsa;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/** Minimal singly linked list used by application services and sorting algorithms. */
public final class LinkedList<T> implements Iterable<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void add(T value) {
        Objects.requireNonNull(value, "LinkedList does not store null values");
        Node<T> node = new Node<>(value);
        if (tail == null) head = node;
        else tail.next = node;
        tail = node;
        size++;
    }

    public T get(int index) {
        checkIndex(index);
        Node<T> node = head;
        for (int i = 0; i < index; i++) node = node.next;
        return node.value;
    }

    public T removeAt(int index) {
        checkIndex(index);
        Node<T> previous = null;
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            previous = current;
            current = current.next;
        }
        if (previous == null) head = current.next;
        else previous.next = current.next;
        if (current == tail) tail = previous;
        size--;
        return current.value;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException(index);
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> current = head;
            @Override public boolean hasNext() { return current != null; }
            @Override public T next() {
                if (current == null) throw new NoSuchElementException();
                T value = current.value;
                current = current.next;
                return value;
            }
        };
    }

    private static final class Node<T> {
        private final T value;
        private Node<T> next;
        private Node(T value) { this.value = value; }
    }
}
