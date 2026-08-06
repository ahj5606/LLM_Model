package com.ahn.infrastructure.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * 메인 모델(8080 포트) 통신용 클라이언트 컴포넌트입니다.
 * Gemma 12B 모델에 접근하여 최종 페르소나 지침과 조회된 컨텍스트(기억들)를 기반으로
 * 사용자 질문에 캐릭터 몰입형 대화 답변을 생성해 냅니다.
 */
@Component
public class MainModelClient {

    private final ChatClient chatClient;

    public MainModelClient(@Qualifier("mainModelChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 페르소나 지침과 사용자 입력을 결합하여 캐릭터 역할 대화 답변을 완성합니다.
     *
     * @param systemPrompt 조립된 과거 기억 데이터와 캐릭터 연기 가이드라인이 명시된 시스템 프롬프트
     * @param userMessage 사용자가 입력한 메시지
     * @return 캐릭터 목소리로 작성된 최종 텍스트 응답
     */
    public String generateResponse(String systemPrompt, String userMessage) {
        return chatClient.prompt()
                .system(systemPrompt)
                .user(userMessage)
                .call()
                .content();
    }
}
