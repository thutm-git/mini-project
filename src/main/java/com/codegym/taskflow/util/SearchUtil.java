package com.codegym.taskflow.util;

import com.codegym.taskflow.model.Task;

import java.util.ArrayList;
import java.util.List;

public final class SearchUtil {
    private SearchUtil() {
    }

    /**
     * Tìm kiếm nhị phân (Binary Search) công việc theo mã id (không phân biệt hoa thường).
     * Điều kiện tiên quyết: danh sách tasks phải được sắp xếp tăng dần theo id (ignoreCase).
     * Độ phức tạp thời gian: O(log n)
     * Độ phức tạp không gian: O(1)
     *
     * @return chỉ số phần tử tìm thấy trong danh sách, hoặc -1 nếu không tìm thấy
     */
    public static int binarySearchById(List<Task> tasks, String id) {
        if (tasks == null || id == null || id.trim().isEmpty()) {
            return -1;
        }
        String target = id.trim();
        int left = 0;
        int right = tasks.size() - 1;
        while (left <= right) {
            int mid = left + (right - left) / 2;
            int cmp = tasks.get(mid).getId().compareToIgnoreCase(target);
            if (cmp == 0) {
                return mid;
            }
            if (cmp < 0) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }
        return -1;
    }

    /**
     * Tìm kiếm tuyến tính (Linear Search) công việc theo từ khóa trong tiêu đề (không phân biệt hoa thường).
     * Độ phức tạp thời gian: O(n)
     * Độ phức tạp không gian: O(k) với k là số kết quả khớp (tối đa O(n))
     */
    public static List<Task> linearSearchByTitle(List<Task> tasks, String keyword) {
        List<Task> result = new ArrayList<>();
        if (tasks == null || keyword == null || keyword.trim().isEmpty()) {
            return result;
        }
        String lowerKeyword = keyword.trim().toLowerCase();
        for (Task task : tasks) {
            if (task.getTitle() != null && task.getTitle().toLowerCase().contains(lowerKeyword)) {
                result.add(task);
            }
        }
        return result;
    }
}
