package com.d208.cs.app.api.config.openapi;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 목록 API의 페이지 번호 설명 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Parameter(description = "페이지 번호 (0부터 시작)", example = "0", schema = @Schema(type = "integer", format = "int32", minimum = "0"))
public @interface PageNumber {
}
