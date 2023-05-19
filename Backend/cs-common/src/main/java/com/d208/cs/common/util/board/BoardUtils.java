package com.d208.cs.common.util.board;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Arrays;
import java.util.List;

public class BoardUtils {
    public static final int ORDER_BY_ASC = 0;       // 오래된 순
    public static final int ORDER_BY_DESC = 1;      // 최신순

    public static final String SORT_BY_ID = "id";
    public static final String SORT_BY_LIKE = "like";
    public static final String SORT_BY_BEST = "best";

    public static final boolean BOARD_DELETE_STATUS_FALSE = false;
    public static final boolean BOARD_DELETE_STATUS_TRUE = true;

    public static PageRequest pageRequestInit(int page, int rowPerPage, String sortBy, int orderBy) {
        if (orderBy == BoardUtils.ORDER_BY_ASC) {
            return PageRequest.of(page, rowPerPage, Sort.by(sortBy));
        } else if (orderBy == BoardUtils.ORDER_BY_DESC) {
            return PageRequest.of(page, rowPerPage, Sort.by(sortBy).descending());
        }

        return null;
    }

    /**
     * 이미지 파일 확장자 검증
     * @param fileExtension
     * @return boolean
     */
    public static boolean checkImageFileExtension(String fileExtension) {
        List<String> extensions = Arrays.asList("jpg", "jpeg", "png", "gif");
        for (String extension: extensions) {
            if (fileExtension.toLowerCase().equals(extension)) {
                return true;
            }
        }

        throw new RuntimeException("파일 확장자가 일치하지 않습니다");
    }
}
