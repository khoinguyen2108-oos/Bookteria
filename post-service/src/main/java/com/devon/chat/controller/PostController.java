package com.devon.chat.controller;


import com.devon.chat.dto.ApiResponse;
import com.devon.chat.dto.request.PostRequest;
import com.devon.chat.dto.response.PageResponse;
import com.devon.chat.dto.response.PostResponse;
import com.devon.chat.service.PostService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class PostController {

    PostService postService;

    @PostMapping("/create")
    ApiResponse<PostResponse> createPost(@RequestBody @Validated PostRequest postRequest, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {

        }
        return ApiResponse.<PostResponse>builder().result(postService.createPost(postRequest)).build();

    }

    @GetMapping("/my-post")
    ApiResponse<PageResponse<PostResponse>> myPosts(@RequestParam(value = "page", required = false, defaultValue = "1") int page,
                                                    @RequestParam(value = "size", required = false, defaultValue = "10") int size) {
        return ApiResponse.<PageResponse<PostResponse>>builder().result(postService.getMyPosts(page,size)).build();
    }
}
