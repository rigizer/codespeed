package com.d208.cs.app.api.service;

import com.d208.cs.common.entity.member.Member;
import org.springframework.data.domain.Page;

public interface BoardServiceWithFilter extends BaseBoardService {
    Page<?> getList(Member member, int page, int rowPerPage, int orderBy, String filter);
}
