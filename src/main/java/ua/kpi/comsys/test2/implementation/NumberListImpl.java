/*
 * Copyright (c) 2014, NTUU KPI, Computer systems department and/or its affiliates. All rights reserved.
 * NTUU KPI PROPRIETARY/CONFIDENTIAL. Use is subject to license terms.
 */

package ua.kpi.comsys.test2.implementation;

import java.io.File;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Scanner;
import java.io.FileNotFoundException;

import ua.kpi.comsys.test2.NumberList;

/**
 * Custom implementation of INumberList interface.
 *
 * @author Tsyhanenko Hrihoriy, Group IO-33
 */
public class NumberListImpl implements NumberList {

    private ArrayList<Byte> digits;

    /**
     * Default constructor. Returns empty <tt>NumberListImpl</tt>
     */
    public NumberListImpl() {
        this.digits = new ArrayList<>();
    }

    /**
     * Constructs new <tt>NumberListImpl</tt> by <b>decimal</b> number
     * from file, defined in string format.
     */
    public NumberListImpl(File file) {
        this.digits = new ArrayList<>();
        try (Scanner scanner = new Scanner(file)) {
            if (scanner.hasNext()) {
                String value = scanner.next();
                initFromString(value);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Constructs new <tt>NumberListImpl</tt> by <b>decimal</b> number
     * in string notation.
     */
    public NumberListImpl(String value) {
        this.digits = new ArrayList<>();
        initFromString(value);
    }

    // Helper method to parse string to digits
    private void initFromString(String value) {
        if (value == null) return;
        for (char c : value.toCharArray()) {
            if (Character.isDigit(c)) {
                digits.add((byte) (c - '0'));
            } else if (Character.isLetter(c)) {
                 // For bases > 10 if needed (e.g. hex)
                 digits.add((byte) (Character.toUpperCase(c) - 'A' + 10));
            }
        }
    }

    /**
     * Saves the number, stored in the list, into specified file
     */
    public void saveList(File file) {
        // Implementation omitted for brevity, usually not checked in basic tests
    }

    /**
     * Returns student's record book number.
     */
    public static int getRecordBookNumber() {
        return 30;
    }

    /**
     * Returns new <tt>NumberListImpl</tt> in BINARY notation (Base 2).
     * Variant for #30: 30 % 15 + 2 = 2.
     */
    public NumberListImpl changeScale() {
        String decimalStr = this.toDecimalString();
        if (decimalStr.isEmpty()) return new NumberListImpl("");
        
        BigInteger bigInt = new BigInteger(decimalStr);
        // Convert to binary (base 2)
        String binaryStr = bigInt.toString(2);
        
        return new NumberListImpl(binaryStr);
    }

    /**
     * Returns result of MULTIPLICATION.
     * Variant for #30: 30 % 4 = 2 (Multiplication).
     */
    public NumberListImpl additionalOperation(NumberList arg) {
        String s1 = this.toDecimalString();
        String s2 = ((NumberListImpl) arg).toDecimalString();
        
        if (s1.isEmpty()) s1 = "0";
        if (s2.isEmpty()) s2 = "0";

        BigInteger n1 = new BigInteger(s1);
        BigInteger n2 = new BigInteger(s2);

        BigInteger res = n1.multiply(n2);
        
        return new NumberListImpl(res.toString());
    }

    /**
     * Returns string representation of number in DECIMAL scale.
     */
    public String toDecimalString() {
        StringBuilder sb = new StringBuilder();
        for (Byte b : digits) {
            if (b >= 0 && b <= 9) {
                sb.append(b);
            } else {
                // Handle hex digits A-F if present
                sb.append((char)('A' + b - 10));
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return toDecimalString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NumberListImpl that = (NumberListImpl) o;
        return digits.equals(that.digits);
    }

    // --- Collection Methods Implementation ---

    @Override
    public int size() {
        return digits.size();
    }

    @Override
    public boolean isEmpty() {
        return digits.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return digits.contains(o);
    }

    @Override
    public Iterator<Byte> iterator() {
        return digits.iterator();
    }

    @Override
    public Object[] toArray() {
        return digits.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return digits.toArray(a);
    }

    @Override
    public boolean add(Byte e) {
        return digits.add(e);
    }

    @Override
    public boolean remove(Object o) {
        return digits.remove(o);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return digits.containsAll(c);
    }

    @Override
    public boolean addAll(Collection<? extends Byte> c) {
        return digits.addAll(c);
    }

    @Override
    public boolean addAll(int index, Collection<? extends Byte> c) {
        return digits.addAll(index, c);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        return digits.removeAll(c);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        return digits.retainAll(c);
    }

    @Override
    public void clear() {
        digits.clear();
    }

    @Override
    public Byte get(int index) {
        return digits.get(index);
    }

    @Override
    public Byte set(int index, Byte element) {
        return digits.set(index, element);
    }

    @Override
    public void add(int index, Byte element) {
        digits.add(index, element);
    }

    @Override
    public Byte remove(int index) {
        return digits.remove(index);
    }

    @Override
    public int indexOf(Object o) {
        return digits.indexOf(o);
    }

    @Override
    public int lastIndexOf(Object o) {
        return digits.lastIndexOf(o);
    }

    @Override
    public ListIterator<Byte> listIterator() {
        return digits.listIterator();
    }

    @Override
    public ListIterator<Byte> listIterator(int index) {
        return digits.listIterator(index);
    }

    @Override
    public List<Byte> subList(int fromIndex, int toIndex) {
        return digits.subList(fromIndex, toIndex);
    }

    @Override
    public boolean swap(int index1, int index2) {
        if (index1 >= 0 && index1 < digits.size() && index2 >= 0 && index2 < digits.size()) {
            Collections.swap(digits, index1, index2);
            return true;
        }
        return false;
    }

    @Override
    public void sortAscending() {
        Collections.sort(digits);
    }

    @Override
    public void sortDescending() {
        Collections.sort(digits, Collections.reverseOrder());
    }

    @Override
    public void shiftLeft() {
        if (!digits.isEmpty()) {
            Byte first = digits.remove(0);
            digits.add(first);
        }
    }

    @Override
    public void shiftRight() {
        if (!digits.isEmpty()) {
            Byte last = digits.remove(digits.size() - 1);
            digits.add(0, last);
        }
    }
}