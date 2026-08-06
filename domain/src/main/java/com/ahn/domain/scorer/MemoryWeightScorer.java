package com.ahn.domain.scorer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 획득한 과거 기억 레코드들의 가중치 랭킹을 연산하는 계산기 컴포넌트입니다.
 * 시간 감쇠 및 속성별 가중치를 부여하는 아래 수학 공식을 따릅니다:
 * W = α * VectorSim + β * Recency + γ * Importance
 */
@Component
public class MemoryWeightScorer {

    private final double alpha;       // 유사도 가중치 스코어 비율
    private final double beta;        // 시간 최신성 가중치 스코어 비율
    private final double gamma;       // 고유 중요도 가중치 스코어 비율
    private final double decayRate;   // 지수 시간 감쇠 파라미터 (시간 단위 decay율)

    public MemoryWeightScorer(
            @Value("${rag.scorer.alpha:0.5}") double alpha,
            @Value("${rag.scorer.beta:0.3}") double beta,
            @Value("${rag.scorer.gamma:0.2}") double gamma,
            @Value("${rag.scorer.decay-rate:0.01}") double decayRate) {
        this.alpha = alpha;
        this.beta = beta;
        this.gamma = gamma;
        this.decayRate = decayRate;
    }

    /**
     * 특정 기억의 최종 통합 가중치 랭킹 점수를 구합니다.
     *
     * @param vectorSimilarity 벡터 저장소(Jaccard 매치) 유사도 (0.0 ~ 1.0)
     * @param timestamp 기억 기록 시점
     * @param importance 기억의 기본 중요도 스코어 (0.0 ~ 1.0)
     * @return 랭킹 정렬 가중치 (W)
     */
    public double calculateWeight(double vectorSimilarity, LocalDateTime timestamp, double importance) {
        double recency = calculateRecencyScore(timestamp);
        return (alpha * vectorSimilarity) + (beta * recency) + (gamma * importance);
    }

    /**
     * 시간 흐름에 따른 감쇠 스코어(Recency)를 연산합니다.
     * 공식: exp(-decayRate * 경과된_시간_Hour)
     *
     * @param timestamp 기억 생성 날짜/시간
     * @return 지수 감소 최신성 지표 (0.0 ~ 1.0 사이 값)
     */
    public double calculateRecencyScore(LocalDateTime timestamp) {
        if (timestamp == null) {
            return 0.0;
        }
        long hoursDiff = Duration.between(timestamp, LocalDateTime.now()).toHours();
        // 지수적 시간 감쇠 적용
        return Math.exp(-decayRate * Math.max(0, hoursDiff));
    }

    public double getAlpha() {
        return alpha;
    }

    public double getBeta() {
        return beta;
    }

    public double getGamma() {
        return gamma;
    }
}
