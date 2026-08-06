package com.ahn.infrastructure.vectorstore;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * Spring AI의 VectorStore를 구현한 커스텀 벡터 저장소 어댑터 클래스입니다.
 * 외부 임베딩 모델 및 벡터 DB 서버가 없이 작동 가능하도록 자바 인메모리 구조로 설계되었으며,
 * 단어 단위 토큰 일치율(Jaccard Similarity)을 사용하여 유사도 스코어를 연산합니다.
 */
@Component
public class CustomVectorStoreAdapter implements VectorStore {

    // 스레드 안전한 인메모리 도큐먼트 보관 리스트
    private final List<Document> documents = new CopyOnWriteArrayList<>();

    /**
     * 애플리케이션 초기화 시 Gemma 캐릭터의 사전 배경지식(기억 데이터) 5개를 자동으로 적재합니다.
     */
    @PostConstruct
    public void init() {
        // 실제 인물 연기에 필요한 사전 기억 레코드를 구축 (개발 이력, 취향, 사용자 정보 등)
        addMemory("Mars Rover의 원격 수신 제어 장치에 발생한 레이스 컨디션 버그를 해결하기 위해 3주 동안 디버깅한 적이 있습니다. 결국 하드웨어 타이머 문제로 밝혀졌지만, 이를 통해 끈기와 시스템 하위 레벨 분석의 중요성을 배웠습니다.", "development", 0.9, 3);
        addMemory("내가 가장 좋아하는 음료는 다크 로스팅된 에스프레소입니다. 에스프레소의 묵직한 카페인은 우아하고 버그 없는 코드를 작성하기 위한 근본적인 연료라고 믿고 있습니다.", "personal", 0.75, 1);
        addMemory("최근에 양자 컴퓨팅에 깊은 흥미를 느끼고 있습니다. 언젠가는 양자 컴퓨터용 컴파일러를 직접 어셈블리어 수준에서 작성하는 것이 꿈입니다.", "future", 0.8, 5);
        addMemory("나는 밤하늘의 별이 쏟아지는 산골 마을에서 자랐습니다. 고요한 밤하늘을 바라보며 자란 유년 시절이 우주와 SF 소설을 사랑하게 된 계기입니다.", "childhood", 0.6, 10);
        addMemory("사용자의입니다. 그는 고성능 백엔드 아키텍처 및 분산 시스템을 연구하는 수석 Java 백엔드 아키텍트입니다.", "user-info", 0.95, 0); // 0일 전 기록됨 (최신 데이터)
    }

    /**
     * 벡터 디비에 보관할 가상 기억 데이터를 추가합니다.
     *
     * @param content 기억 내용
     * @param category 카테고리
     * @param importance 중요도 스코어 (0.0 ~ 1.0)
     * @param daysAgo 며칠 전에 발생한 기억인지 설정 (시간 감쇠 연산용)
     */
    private void addMemory(String content, String category, double importance, int daysAgo) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("category", category);
        metadata.put("importance", importance);
        metadata.put("timestamp", LocalDateTime.now().minusDays(daysAgo).toString());
        
        documents.add(new Document(UUID.randomUUID().toString(), content, metadata));
    }

    @Override
    public void add(List<Document> documents) {
        this.documents.addAll(documents);
    }

    @Override
    public Optional<Boolean> delete(List<String> idList) {
        boolean removed = this.documents.removeIf(doc -> idList.contains(doc.getId()));
        return Optional.of(removed);
    }

    @Override
    public List<Document> similaritySearch(String query) {
        return similaritySearch(SearchRequest.query(query).withTopK(4));
    }

    /**
     * 자카드 유사도 분석 엔진을 활용한 유사도 매칭 검색을 수행합니다.
     *
     * @param request 검색 요청 정보 (검색 쿼리, TopK 개수, 임계치 등 포함)
     * @return 유사도 필터링 및 유사도 스코어가 메타데이터에 추가된 도큐먼트 리스트
     */
    @Override
    public List<Document> similaritySearch(SearchRequest request) {
        String query = request.getQuery();
        int topK = request.getTopK();
        double threshold = request.getSimilarityThreshold();

        List<ScoredDocument> scoredDocs = new ArrayList<>();

        for (Document doc : documents) {
            double similarity = calculateJaccardSimilarity(query, doc.getContent());
            if (similarity >= threshold) {
                // 원본 도큐먼트를 복사하여 유사도 점수를 메타데이터에 주입
                Map<String, Object> newMetadata = new HashMap<>(doc.getMetadata());
                newMetadata.put("similarity", similarity);
                // Spring AI 명세 준수를 위해 거리 값 추가 주입 (거리 = 1.0 - 유사도)
                newMetadata.put("distance", 1.0 - similarity);
                
                Document scoredDoc = new Document(doc.getId(), doc.getContent(), newMetadata);
                scoredDocs.add(new ScoredDocument(scoredDoc, similarity));
            }
        }

        // 유사도 스코어 역순 정렬 (높은 유사도가 우선순위를 가짐)
        scoredDocs.sort((a, b) -> Double.compare(b.similarity, a.similarity));

        return scoredDocs.stream()
                .limit(topK)
                .map(sd -> sd.document)
                .collect(Collectors.toList());
    }

    /**
     * 두 텍스트 간의 자카드 유사도를 계산합니다.
     * 단어 합집합 대비 교집합의 비율을 계산하여 0.0 ~ 1.0의 결과값을 반환합니다.
     */
    private double calculateJaccardSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) return 0.0;
        Set<String> set1 = tokenize(s1);
        Set<String> set2 = tokenize(s2);
        
        if (set1.isEmpty() && set2.isEmpty()) return 1.0;
        if (set1.isEmpty() || set2.isEmpty()) return 0.0;

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        return (double) intersection.size() / union.size();
    }

    /**
     * 한국어 형태소나 영단어를 식별하기 위해 특수문자를 제거하고 공백 단위로 형태소를 분리합니다.
     */
    private Set<String> tokenize(String text) {
        String[] words = text.toLowerCase()
                .replaceAll("[^a-zA-Z0-9가-힣\\s]", "")
                .split("\\s+");
        Set<String> set = new HashSet<>();
        for (String w : words) {
            if (!w.trim().isEmpty()) {
                set.add(w.trim());
            }
        }
        return set;
    }

    /**
     * 스코어링 정렬 연산용 불변 내부 클래스
     */
    private static class ScoredDocument {
        final Document document;
        final double similarity;

        ScoredDocument(Document document, double similarity) {
            this.document = document;
            this.similarity = similarity;
        }
    }
}
