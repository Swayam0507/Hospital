package DS;

import Hospital_Management.Patient;

public class Ds_Imple {
    public static class Node {
        public Patient data;
        public Node next;

        Node(Patient data) {
            this.data = data;
        }
    }

    public static Node head;
    public static Node tail;
    public static int size;

    public static boolean isEmpty() {
        return head == null;
    }

    public void add(Patient patient) {
        Node newNode = new Node(patient);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    // Remove first node
    public static Patient removeFirst() {
        if (isEmpty()) return null;
        Patient val = head.data;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return val;
    }

    // Remove by patient ID
    public static boolean removeById(int id) {
        if (isEmpty()) return false;
        if (head.data.getId() == id) {
            removeFirst();
            return true;
        }
        Node prev = head, cur = head.next;
        while (cur != null) {
            if (cur.data.getId() == id) {
                prev.next = cur.next;
                if (cur == tail) tail = prev;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    // Contains by ID
    public boolean contains(Patient target) {
        if (target == null) return false;
        int targetId = target.getId();
        Node current = head;
        while (current != null) {
            if (current.data != null && current.data.getId() == targetId) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    public void display() {
        System.out.println("=============== PATIENT TABLE =====================");
        System.out.printf("| %-4s | %-15s | %-15s | %-4s |%n", "ID", "Name", "Disease", "Age");
        System.out.println("---------------------------------------------------");
        Node current = head;
        while (current != null) {
            Patient p = current.data;
            System.out.printf("| %-4d | %-15s | %-15s | %-4d |%n",
                    p.getId(), safe(p.getName()), safe(p.getDisease()), p.getAge());
            current = current.next;
        }
        System.out.println("---------------------------------------------------");
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    public void clear() {
        head = tail = null;
        size = 0;
    }
}

