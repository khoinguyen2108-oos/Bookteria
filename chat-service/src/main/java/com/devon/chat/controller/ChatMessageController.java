package com.devon.chat.controller;

import com.devon.chat.dto.ApiResponse;
import com.devon.chat.dto.request.ChatMessageRequest;
import com.devon.chat.dto.response.ChatMessageResponse;
import com.devon.chat.service.ChatMessageService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/messages")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatMessageController {

    ChatMessageService chatMessageService;

    @PostMapping("/create")
    ResponseEntity<ApiResponse<ChatMessageResponse>> create(@RequestBody @Valid ChatMessageRequest request, BindingResult bindingResult) {
        if(bindingResult.hasErrors()) {
            // Handle validation errors here, e.g., return an error response
            return ResponseEntity.badRequest().body(ApiResponse.<ChatMessageResponse>builder().result(null).build());
        }

        return ResponseEntity.ok(ApiResponse.<ChatMessageResponse>builder().result(chatMessageService.create(request)).build());
    }

    @GetMapping
    ApiResponse<List<ChatMessageResponse>> getMessages(@RequestParam("conversationId") String conversationId) {
        return ApiResponse.<List<ChatMessageResponse>>builder().result(chatMessageService.getMessages(conversationId)).build();
    }
}
