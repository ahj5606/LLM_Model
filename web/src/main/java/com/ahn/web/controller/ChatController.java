package com.ahn.web.controller;

import com.ahn.domain.service.DualModelRagPipelineService;
import com.ahn.domain.service.DualModelRagPipelineService.PipelineResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * web 모듈에서 대화 요청을 받아 domain 모듈의 DualModelRagPipelineService를 호출하는 컨트롤러입니다.
 */
@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final DualModelRagPipelineService pipelineService;

    public ChatController(DualModelRagPipelineService pipelineService) {
        this.pipelineService = pipelineService;
    }

    /**
     * 사용자의 대화 메시지를 수신하여 RAG 파이프라인을 처리한 뒤 결과를 반환합니다.
     *
     * @param request 사용자 메시지를 포함한 요청 바디
     * @return 파이프라인 처리 결과
     */
    @PostMapping
    public ResponseEntity<PipelineResult> processChat(@RequestBody ChatRequest request) {
        if (request.message() == null || request.message().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        PipelineResult result = pipelineService.executePipeline(request.message());
        return ResponseEntity.ok(result);
    }

    /**
     * API 요청 전송 규격을 위한 레코드 클래스입니다.
     */
    public record ChatRequest(String message) {}
}
