package com.d208.cs.app.api.service;

import com.d208.cs.common.entity.member.Member;

public interface BaseBoardService {
    <T> T getDetail(Member member, int id);
    <T> int insert(Member member, T board);
    <T> int update(Member member, T board);
    void delete(Member member, int id);
}
