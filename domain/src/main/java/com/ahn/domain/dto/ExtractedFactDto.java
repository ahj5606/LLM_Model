package com.ahn.domain.dto;

import java.util.List;

/**
 * 서브 모델을 통해 분석 대상 대화에서 추출된 팩트 리스트, 키워드 목록, 카테고리를 저장하는 데이터 전송 객체(DTO) 레코드입니다.
 */
public record ExtractedFactDto(
    List<String> facts,
    List<String> keywords,
    String category
) {}
