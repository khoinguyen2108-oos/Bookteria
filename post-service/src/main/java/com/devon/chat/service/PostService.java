package com.devon.chat.service;

import com.devon.chat.dto.request.PostRequest;
import com.devon.chat.dto.response.PageResponse;
import com.devon.chat.dto.response.PostResponse;

public interface PostService {
    PostResponse createPost(PostRequest postRequest);

    PageResponse<PostResponse> getMyPosts(int page, int size);
}
