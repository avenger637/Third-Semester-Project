package com.eventsphere.dsa;

import java.util.Objects;

/** Separate-chaining hash table for constant-average-time in-memory lookups. */
public final class HashTable<K, V> {
    private static final double MAX_LOAD = 0.75;
    private Entry<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public HashTable() { buckets = (Entry<K, V>[]) new Entry[16]; }

    public V get(K key) {
        Objects.requireNonNull(key, "key");
        for (Entry<K, V> e = buckets[index(key)]; e != null; e = e.next)
            if (e.key.equals(key)) return e.value;
        return null;
    }

    public void put(K key, V value) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        int i = index(key);
        for (Entry<K, V> e = buckets[i]; e != null; e = e.next) {
            if (e.key.equals(key)) { e.value = value; return; }
        }
        buckets[i] = new Entry<>(key, value, buckets[i]);
        size++;
        if ((double) size / buckets.length > MAX_LOAD) resize();
    }

    public V remove(K key) {
        Objects.requireNonNull(key, "key");
        int i = index(key);
        Entry<K, V> previous = null;
        for (Entry<K, V> e = buckets[i]; e != null; e = e.next) {
            if (e.key.equals(key)) {
                if (previous == null) buckets[i] = e.next;
                else previous.next = e.next;
                size--;
                return e.value;
            }
            previous = e;
        }
        return null;
    }

    public int size() { return size; }
    public void clear() {
        @SuppressWarnings("unchecked") Entry<K, V>[] empty = (Entry<K, V>[]) new Entry[16];
        buckets = empty;
        size = 0;
    }

    private int index(K key) { return (key.hashCode() & 0x7fffffff) % buckets.length; }

    @SuppressWarnings("unchecked")
    private void resize() {
        Entry<K, V>[] old = buckets;
        buckets = (Entry<K, V>[]) new Entry[old.length * 2];
        size = 0;
        for (Entry<K, V> head : old) {
            for (Entry<K, V> e = head; e != null; e = e.next) put(e.key, e.value);
        }
    }

    private static final class Entry<K, V> {
        private final K key;
        private V value;
        private Entry<K, V> next;
        private Entry(K key, V value, Entry<K, V> next) {
            this.key = key; this.value = value; this.next = next;
        }
    }
}
