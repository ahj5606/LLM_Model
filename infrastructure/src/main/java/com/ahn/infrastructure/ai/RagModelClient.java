package com.ahn.infrastructure.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * 서브 모델(8081 포트) 통신용 클라이언트 컴포넌트입니다.
 * 3B 파라미터 크기의 경량화 모델에 접근하여 사용자 입력 메시지로부터 
 * RAG 검색을 수행하기 위한 핵심 팩트 및 키워드 구조를 JSON 형태로 추출하는 역할을 전담합니다.
 */
@Component
public class RagModelClient {

    private final ChatClient chatClient;

    public RagModelClient(@Qualifier("subModelChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 사용자 대화 메시지로부터 관련 사실(facts), 키워드(keywords), 주제 분류(category)를 추출합니다.
     * LLM이 지정된 규격의 JSON 스키마를 엄격히 준수하도록 안내하는 프롬프트를 처리합니다.
     *
     * @param userMessage 사용자 입력 텍스트 메시지
     * @return 팩트, 키워드, 카테고리 속성이 정리된 로우(Raw) JSON 형태의 결과 텍스트
     */
    public String extractFactsJson(String userMessage) {
        String promptTemplate = """
            사용자 입력 메시지: "%s"
            
            위 메시지를 분석하여 대화의 중요한 사실들(facts), 벡터 검색에 사용할 명사 위주의 검색 키워드(keywords), 그리고 대화 주제의 카테고리(category)를 추출해 주세요.
            반드시 아래 명시된 JSON 스키마 구조로만 응답해야 하며, 백틱(```json) 마크다운이나 기타 텍스트 설명을 절대로 포함하지 않는 순수 JSON만 출력하세요.
            
            JSON Schema:
            {
              "facts": ["주요 사실 내용 1", "주요 사실 내용 2"],
              "keywords": ["키워드1", "키워드2", "키워드3"],
              "category": "주제 카테고리 (예: 개발, 개인사, 미래계획, 유년기 등)"
            }
            """;

        return chatClient.prompt()
                .user(String.format(promptTemplate, userMessage))
                .call()
                .content();
    }
}
