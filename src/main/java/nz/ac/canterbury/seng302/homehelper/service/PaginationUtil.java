package nz.ac.canterbury.seng302.homehelper.service;

import java.util.ArrayList;
import java.util.List;

public class PaginationUtil {
    public static <T> List<T> getPage(List<T> allItems, int pageNumber, int pageSize) {
        int totalItems = allItems.size();
        int fromIndex = (pageNumber - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, totalItems);

        if (fromIndex >= totalItems || fromIndex < 0) {
            return List.of();
        }

        return allItems.subList(fromIndex, toIndex);
    }

    public static int getLastPageNumber(int totalItems, int pageSize) {
        return (int) Math.ceil((double) totalItems / pageSize);
    }

    public static List<Integer> getPageNumbers(int totalItems, int pageSize) {
        List<Integer> nums = new ArrayList<>();
        for (int i = 1; i <= getLastPageNumber(totalItems, pageSize); i++) {
            nums.add(i);
        }
        return nums;
    }
}