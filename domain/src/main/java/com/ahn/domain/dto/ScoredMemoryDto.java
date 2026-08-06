package com.ahn.domain.dto;

import java.time.LocalDateTime;

/**
 * RAG 메모리 조회 시 계산된 세부 랭킹 점수 정보(자카드 유사도, 시간 경과 최신성, 고유 중요도 및 종합 가중치 점수)를 보관하는 데이터 전송 객체(DTO) 레코드입니다.
 */
public record ScoredMemoryDto(
    String content,
    double vectorSimilarity,
    double recencyScore,
    double importanceScore,
    double finalScore,
    LocalDateTime timestamp
) {}
