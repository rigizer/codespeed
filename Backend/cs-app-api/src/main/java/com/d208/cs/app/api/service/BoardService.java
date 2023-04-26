package com.d208.cs.app.api.service;

import org.springframework.data.domain.Page;

public interface BoardService extends BaseBoardService {
    Page<?> getList(int page, int rowPerPage);
}
