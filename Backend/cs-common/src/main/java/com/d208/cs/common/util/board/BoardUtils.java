package com.d208.cs.common.util.board;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;


public class BoardUtils {
    public static final int ORDER_BY_ASC = 0;       // 오래된 순
    public static final int ORDER_BY_DESC = 1;      // 최신순

    public static final String SORT_BY_ID = "id";
    public static final String SORT_BY_LIKE = "like";
    public static final String SORT_BY_BEST = "best";

    public static final int MAX_ROW_PER_PAGE = 100; // 앱이 한 번에 99개까지 요청함

    public static final boolean BOARD_DELETE_STATUS_FALSE = false;
    public static final boolean BOARD_DELETE_STATUS_TRUE = true;

    public static PageRequest pageRequestInit(int page, int rowPerPage, String sortBy, int orderBy) {
        rowPerPage = Math.min(rowPerPage, MAX_ROW_PER_PAGE);

        if (orderBy == BoardUtils.ORDER_BY_ASC) {
            return PageRequest.of(page, rowPerPage, Sort.by(sortBy));
        } else if (orderBy == BoardUtils.ORDER_BY_DESC) {
            return PageRequest.of(page, rowPerPage, Sort.by(sortBy).descending());
        }

        return null;
    }
}
