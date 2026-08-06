package com.ahn.infrastructure.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * AI 클라이언트 설정 클래스.
 * Spring AI의 OpenAI 호환 API 지원을 활용하여 2개의 독립적인 ChatClient 빈을 구성합니다.
 * - 서브 모델 (Port 8081: 엄격한 JSON 정보 추출용, 낮은 온도의 설정)
 * - 메인 모델 (Port 8080: 창의적이고 감정적인 캐릭터 페르소나 연기용, 높은 온도의 설정)
 */
@Configuration
public class AiClientConfig {

    @Value("${ai.sub-model.base-url:http://localhost:8081}")
    private String subModelBaseUrl;

    @Value("${ai.sub-model.api-key:mock-key}")
    private String subModelApiKey;

    @Value("${ai.sub-model.name:sub-model-3b}")
    private String subModelName;

    @Value("${ai.main-model.base-url:http://localhost:8080}")
    private String mainModelBaseUrl;

    @Value("${ai.main-model.api-key:mock-key}")
    private String mainModelApiKey;

    @Value("${ai.main-model.name:gemma-12b}")
    private String mainModelName;

    /**
     * 8081 포트의 서브 모델(JSON 팩트/키워드 추출용)을 연동하기 위한 ChatClient 빈을 구성합니다.
     * 엄격하고 정확한 추출을 위해 온도를 0.0f로 설정합니다.
     */
    @Bean
    @Qualifier("subModelChatClient")
    public ChatClient subModelChatClient() {
        // 서브 모델의 포트인 8081 엔드포인트를 가리키는 OpenAiApi 구성
        OpenAiApi openAiApi = new OpenAiApi(subModelBaseUrl, subModelApiKey);
        
        // JSON 형태의 결과 추출에 최적화되도록 온도를 0.0f로 고정 설정
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .withModel(subModelName)
                .withTemperature(0.0f)
                .build();

        OpenAiChatModel chatModel = new OpenAiChatModel(openAiApi, options);
        
        return ChatClient.builder(chatModel).build();
    }

    /**
     * 8080 포트의 메인 모델(Gemma 12B 페르소나 연기용)을 연동하기 위한 ChatClient 빈을 구성합니다.
     * 다채롭고 자연스러운 캐릭터 연기를 위해 온도를 0.7f로 설정합니다.
     */
    @Bean
    @Primary
    @Qualifier("mainModelChatClient")
    public ChatClient mainModelChatClient() {
        // 메인 모델의 포트인 8080 엔드포인트를 가리키는 OpenAiApi 구성
        OpenAiApi openAiApi = new OpenAiApi(mainModelBaseUrl, mainModelApiKey);
        
        // 개성 있고 자연스러운 응답 생성을 위해 온도를 0.7f로 설정
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .withModel(mainModelName)
                .withTemperature(0.7f)
                .build();

        OpenAiChatModel chatModel = new OpenAiChatModel(openAiApi, options);
        
        return ChatClient.builder(chatModel).build();
    }
}
