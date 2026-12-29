package com.d208.cs.app.api.config.openapi;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 목록 API의 페이지 크기 설명. 상한은 거부하지 않고 줄여서 처리하므로 스키마에 maximum을 넣지 않는다. */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Parameter(description = "페이지당 항목 수. 100보다 크면 100으로 처리합니다.", example = "10", schema = @Schema(type = "integer", format = "int32", minimum = "1"))
public @interface RowPerPage {
}
