package com.d208.cs.app.api.service;

public interface BaseBoardService {
    <T> T getDetail(int id);
    <T> int insert(T board);
    <T> int update(T board);
    void delete(int id);
}
