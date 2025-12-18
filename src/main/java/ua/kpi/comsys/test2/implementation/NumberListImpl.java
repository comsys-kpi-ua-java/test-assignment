package ua.kpi.comsys.test2.implementation;

import java.io.*;
import java.math.BigInteger;
import java.util.*;

import ua.kpi.comsys.test2.NumberList;

/**
 * Реалізація для студента з порядковим номером 5.
 * Тип: Кільцевий двонаправлений список.
 * Основна система: Двійкова (Binary).
 * Додаткова система: Трійкова (Ternary).
 * Операція: AND.
 *
 * @author [Зубенко Єгор Сергійович]
 * @group [ІК-32]
 * @recordBook 5
 */
public class NumberListImpl implements NumberList {

    private static class Node {
        byte value;
        Node next;
        Node prev;

        Node(byte value) {
            this.value = value;
        }
    }

    private Node head = null;
    private int size = 0;
    private int radix = 2;

    /**
     * Default constructor.
     */
    public NumberListImpl() {
    }

    /**
     * Constructs by decimal number from file.
     */
    public NumberListImpl(File file) {
        try (Scanner scanner = new Scanner(file)) {
            if (scanner.hasNext()) {
                initFromDecimalString(scanner.next());
            }
        } catch (FileNotFoundException e) {
            System.err.println("File not found: " + e.getMessage());
        }
    }

    /**
     * Constructs by decimal number in string notation.
     */
    public NumberListImpl(String value) {
        this();
        this.radix = 2;
        initFromDecimalString(value);
    }

    private void initFromDecimalString(String decimalStr) {

        this.head = null;
        this.size = 0;

        if (decimalStr == null) {
            return;
        }

        String trimmed = decimalStr.trim();
        if (trimmed.isEmpty()) {
            return;
        }

        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (!Character.isDigit(c)) {
                return;
            }
        }

        if (trimmed.length() > 1 && trimmed.charAt(0) == '0') {
            return;
        }

        try {

            BigInteger bi = new BigInteger(trimmed);

            String rep = bi.toString(this.radix);

            for (char c : rep.toCharArray()) {
                int digit = Character.getNumericValue(c);
                if (digit >= 0 && digit < this.radix) {
                    this.add((byte) digit);
                } else {
                    this.head = null;
                    this.size = 0;
                    return;
                }
            }
        } catch (Exception e) {
            this.head = null;
            this.size = 0;
        }
    }


    public void saveList(File file) {
        try (PrintWriter out = new PrintWriter(file)) {
            out.print(toDecimalString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static int getRecordBookNumber() {
        return 5;
    }


    public NumberListImpl changeScale() {
        if (isEmpty()) return new NumberListImpl();

        int newRadix = (this.radix == 2) ? 3 : 2;

        BigInteger decimal = new BigInteger(toDecimalString());
        String newStr = decimal.toString(newRadix);

        NumberListImpl result = new NumberListImpl();
        result.radix = newRadix;
        for (char c : newStr.toCharArray()) {
            result.add((byte) Character.getNumericValue(c));
        }
        return result;
    }



    public NumberListImpl additionalOperation(NumberList arg) {
        if (arg == null) return null;

        BigInteger b1 = new BigInteger(this.toDecimalString(), 10);

        String argDecimal = (arg instanceof NumberListImpl)
            ? ((NumberListImpl) arg).toDecimalString()
            : new BigInteger(arg.toString().replaceAll("\\s+", ""), 2).toString(10);

        BigInteger b2 = new BigInteger(argDecimal, 10);

        BigInteger resultAnd = b1.and(b2);

        return new NumberListImpl(resultAnd.toString(10));
    }

    private String toCurrentScaleString() {
        if (isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Byte b : this) {
            sb.append(Integer.toString(b, this.radix));
        }
        return sb.toString();
    }


    public String toDecimalString() {
        if (isEmpty()) return "0";
        return new BigInteger(toCurrentScaleString(), this.radix).toString(10);
    }

    @Override
    public String toString() {
        return toCurrentScaleString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof List)) return false;

        if (o instanceof NumberListImpl) {
            return this.toDecimalString().equals(((NumberListImpl) o).toDecimalString());
        }

        List<?> other = (List<?>) o;
        if (size() != other.size()) return false;
        Iterator<Byte> e1 = this.iterator();
        Iterator<?> e2 = other.iterator();
        while (e1.hasNext() && e2.hasNext()) {
            if (!Objects.equals(e1.next(), e2.next())) return false;
        }
        return true;
    }

    // --- List Implementation Methods ---

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public boolean contains(Object o) {
        return indexOf(o) != -1;
    }

    @Override
    public Iterator<Byte> iterator() {
        return new Iterator<Byte>() {
            private Node curr = head;
            private int count = 0;
            private Node lastReturned = null;

            @Override
            public boolean hasNext() {
                return count < size;
            }

            @Override
            public Byte next() {
                if (!hasNext()) throw new NoSuchElementException();
                lastReturned = curr;
                byte val = curr.value;
                curr = curr.next;
                count++;
                return val;
            }

            @Override
            public void remove() {
                if (lastReturned == null) throw new IllegalStateException();
                removeNode(lastReturned);
                lastReturned = null;
                count--;
            }
        };
    }

    private void removeNode(Node node) {
        if (size == 1) {
            head = null;
        } else {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            if (node == head) head = node.next;
        }
        size--;
    }

    @Override
    public Object[] toArray() {
        Object[] result = new Object[size];
        int i = 0;
        for (Byte b : this) result[i++] = b;
        return result;
    }

    @Override
    public <T> T[] toArray(T[] a) {
        // Not implemented by task requirement
        return null;
    }

    @Override
    public boolean add(Byte e) {
        Node newNode = new Node(e);
        if (head == null) {
            head = newNode;
            head.next = head;
            head.prev = head;
        } else {
            Node tail = head.prev;
            tail.next = newNode;
            newNode.prev = tail;
            newNode.next = head;
            head.prev = newNode;
        }
        size++;
        return true;
    }

    @Override
    public boolean remove(Object o) {
        int index = indexOf(o);
        if (index != -1) {
            remove(index);
            return true;
        }
        return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        for (Object e : c) if (!contains(e)) return false;
        return true;
    }

    @Override
    public boolean addAll(Collection<? extends Byte> c) {
        for (Byte b : c) add(b);
        return !c.isEmpty();
    }

    @Override
    public boolean addAll(int index, Collection<? extends Byte> c) {
        if (index < 0 || index > size) throw new IndexOutOfBoundsException();
        for (Byte b : c) add(index++, b);
        return !c.isEmpty();
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean modified = false;
        Iterator<Byte> it = iterator();
        while (it.hasNext()) {
            if (c.contains(it.next())) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean modified = false;
        Iterator<Byte> it = iterator();
        while (it.hasNext()) {
            if (!c.contains(it.next())) {
                it.remove();
                modified = true;
            }
        }
        return modified;
    }

    @Override
    public void clear() {
        head = null;
        size = 0;
    }

    @Override
    public Byte get(int index) {
        return getNode(index).value;
    }

    @Override
    public Byte set(int index, Byte element) {
        Node n = getNode(index);
        byte old = n.value;
        n.value = element;
        return old;
    }

    @Override
    public void add(int index, Byte element) {
        if (index < 0 || index > size) throw new IndexOutOfBoundsException();
        if (index == size) {
            add(element);
            return;
        }
        Node nextNode = getNode(index);
        Node newNode = new Node(element);
        Node prevNode = nextNode.prev;

        newNode.next = nextNode;
        newNode.prev = prevNode;
        prevNode.next = newNode;
        nextNode.prev = newNode;
        if (index == 0) head = newNode;
        size++;
    }

    @Override
    public Byte remove(int index) {
        Node target = getNode(index);
        byte val = target.value;
        removeNode(target);
        return val;
    }

    @Override
    public int indexOf(Object o) {
        if (!(o instanceof Byte)) return -1;
        byte target = (Byte) o;
        int i = 0;
        for (Byte b : this) {
            if (b == target) return i;
            i++;
        }
        return -1;
    }

    @Override
    public int lastIndexOf(Object o) {
        if (!(o instanceof Byte)) return -1;
        byte target = (Byte) o;
        if (head == null) return -1;
        Node curr = head.prev;
        for (int i = size - 1; i >= 0; i--) {
            if (curr.value == target) return i;
            curr = curr.prev;
        }
        return -1;
    }

    private Node getNode(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException();
        Node curr = head;
        for (int i = 0; i < index; i++) curr = curr.next;
        return curr;
    }

    @Override
    public ListIterator<Byte> listIterator() {
        return listIterator(0);
    }

    @Override
    public ListIterator<Byte> listIterator(int index) {
        return new ListIterator<Byte>() {
            private Node nextN = (index == size) ? head : getNode(index);
            private int cursor = index;

            @Override public boolean hasNext() { return cursor < size; }
            @Override public Byte next() {
                if (!hasNext()) throw new NoSuchElementException();
                Byte val = nextN.value;
                nextN = nextN.next;
                cursor++;
                return val;
            }
            @Override public boolean hasPrevious() { return cursor > 0; }
            @Override public Byte previous() {
                if (!hasPrevious()) throw new NoSuchElementException();
                nextN = nextN.prev;
                cursor--;
                return nextN.value;
            }
            @Override public int nextIndex() { return cursor; }
            @Override public int previousIndex() { return cursor - 1; }
            @Override public void remove() { throw new UnsupportedOperationException(); }
            @Override public void set(Byte b) { throw new UnsupportedOperationException(); }
            @Override public void add(Byte b) { throw new UnsupportedOperationException(); }
        };
    }

    @Override
    public List<Byte> subList(int fromIndex, int toIndex) {
        if (fromIndex < 0 || toIndex > size || fromIndex > toIndex) throw new IndexOutOfBoundsException();
        NumberListImpl sub = new NumberListImpl();
        Node curr = getNode(fromIndex);
        for (int i = 0; i < (toIndex - fromIndex); i++) {
            sub.add(curr.value);
            curr = curr.next;
        }
        return sub;
    }

    @Override
    public boolean swap(int index1, int index2) {
        if (index1 < 0 || index1 >= size || index2 < 0 || index2 >= size) return false;
        Node n1 = getNode(index1);
        Node n2 = getNode(index2);
        byte temp = n1.value;
        n1.value = n2.value;
        n2.value = temp;
        return true;
    }

    @Override
    public void sortAscending() {
        if (size < 2) return;
        boolean swapped;
        do {
            swapped = false;
            Node curr = head;
            for (int i = 0; i < size - 1; i++) {
                if (curr.value > curr.next.value) {
                    byte temp = curr.value;
                    curr.value = curr.next.value;
                    curr.next.value = temp;
                    swapped = true;
                }
                curr = curr.next;
            }
        } while (swapped);
    }

    @Override
    public void sortDescending() {
        if (size < 2) return;
        boolean swapped;
        do {
            swapped = false;
            Node curr = head;
            for (int i = 0; i < size - 1; i++) {
                if (curr.value < curr.next.value) {
                    byte temp = curr.value;
                    curr.value = curr.next.value;
                    curr.next.value = temp;
                    swapped = true;
                }
                curr = curr.next;
            }
        } while (swapped);
    }

    @Override
    public void shiftLeft() {
        if (size > 1) head = head.next;
    }

    @Override
    public void shiftRight() {
        if (size > 1) head = head.prev;
    }
}
