package com.codegym.taskflow.util;

import java.util.Comparator;
import java.util.List;

public final class SortUtil {
    private SortUtil() {
    }

    /**
     * Sắp xếp nổi bọt (Bubble Sort) trên danh sách generic theo Comparator.
     * Độ phức tạp thời gian:
     * - Trường hợp xấu nhất / trung bình: O(n^2)
     * - Trường hợp tốt nhất (đã sắp xếp sẵn): O(n)
     * Độ phức tạp không gian: O(1)
     */
    public static <T> void bubbleSort(List<T> list, Comparator<T> comparator) {
        if (list == null || comparator == null || list.size() < 2) {
            return;
        }
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (comparator.compare(list.get(j), list.get(j + 1)) > 0) {
                    T temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    /**
     * Sắp xếp chèn (Insertion Sort) trên danh sách generic theo Comparator.
     * Độ phức tạp thời gian:
     * - Trường hợp xấu nhất / trung bình: O(n^2)
     * - Trường hợp tốt nhất (đã sắp xếp sẵn): O(n)
     * Độ phức tạp không gian: O(1)
     */
    public static <T> void insertionSort(List<T> list, Comparator<T> comparator) {
        if (list == null || comparator == null || list.size() < 2) {
            return;
        }
        for (int i = 1; i < list.size(); i++) {
            T key = list.get(i);
            int j = i - 1;
            while (j >= 0 && comparator.compare(list.get(j), key) > 0) {
                list.set(j + 1, list.get(j));
                j--;
            }
            list.set(j + 1, key);
        }
    }
}
