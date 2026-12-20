package members.member1;

import app.Student;

public class MyHashTable {
    private static class Node {
        String key; // MSSV
        Student value;
        Node next;

        Node(String key, Student value) {
            this.key = key;
            this.value = value;
        }
    }

    private Node[] buckets;
    private int size;
    private int capacity;
    private int collisionCount; // Đếm số lần đụng độ để đưa vào báo cáo/demo

    public MyHashTable(int initialCapacity) {
        this.capacity = Math.max(8, initialCapacity);
        this.buckets = new Node[this.capacity];
        this.size = 0;
        this.collisionCount = 0;
    }

    public MyHashTable() {
        this(16);
    }

    // Hàm băm tự viết (đa thức cơ số 31)
    private int hash(String key) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) {
            h = 31 * h + key.charAt(i);
        }
        return (h & 0x7fffffff) % capacity;
    }

    public void put(String key, Student value) {
        if ((double) (size + 1) / capacity >= 0.75) {
            rehash();
        }
        int index = hash(key);
        Node head = buckets[index];

        // Nếu MSSV đã tồn tại thì cập nhật thông tin
        Node curr = head;
        while (curr != null) {
            if (curr.key.equals(key)) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }

        // Nếu ô bucket đã có phần tử -> ghi nhận đụng độ
        if (head != null) {
            collisionCount++;
        }
        Node newNode = new Node(key, value);
        newNode.next = head;
        buckets[index] = newNode;
        size++;
    }

    public Student get(String key) {
        int index = hash(key);
        Node curr = buckets[index];
        while (curr != null) {
            if (curr.key.equals(key)) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    public boolean remove(String key) {
        int index = hash(key);
        Node curr = buckets[index];
        Node prev = null;

        while (curr != null) {
            if (curr.key.equals(key)) {
                if (prev == null) {
                    buckets[index] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    private void rehash() {
        Node[] oldBuckets = buckets;
        capacity *= 2;
        buckets = new Node[capacity];
        size = 0;
        collisionCount = 0;

        for (Node head : oldBuckets) {
            Node curr = head;
            while (curr != null) {
                put(curr.key, curr.value);
                curr = curr.next;
            }
        }
    }

    public int size() { return size; }
    public int getCapacity() { return capacity; }
    public int getCollisionCount() { return collisionCount; }
}