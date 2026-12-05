package com.devon.chat.service;

import com.devon.chat.client.ProfileClient;
import com.devon.chat.converter.DateTimeFormatter;
import com.devon.chat.dto.request.PostRequest;
import com.devon.chat.dto.response.PageResponse;
import com.devon.chat.dto.response.PostResponse;
import com.devon.chat.dto.response.UserProfileResponse;
import com.devon.chat.entity.Post;
import com.devon.chat.mapper.PostMapper;
import com.devon.chat.repository.PostRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class PostServiceImpl implements PostService {

    PostRepository postRepository;
    PostMapper postMapper;
    DateTimeFormatter dateTimeFormatter;
    ProfileClient profileClient;

    @Override
    public PostResponse createPost(PostRequest postRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName(); // subject in JWT token is the userId

        Post post = Post.builder()
                .content(postRequest.getContent())
                .userId(userId)
                .createdDate(Instant.now())
                .modifiedDate(Instant.now())
                .build();

        post = postRepository.save(post);
        return postMapper.toPostResponse(post);
    }

    @Override
    public PageResponse<PostResponse> getMyPosts(int page, int size) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName(); // subject in JWT token is the userId

        UserProfileResponse userProfile = null;
        try{
            userProfile = profileClient.getProfile(userId).getResult();
        }catch (Exception e){
            // Log the error and continue without user profile
            log.info("Error while getting user profile for userId {}: {}", userId, e.getMessage());
        }
        Sort sort = Sort.by("createdDate").descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);
        var pageData = postRepository.findAllByUserId(userId,pageable);

        String username = userProfile != null ? userProfile.getUsername() : null;
        var postList = pageData.getContent().stream().map(post -> {
            PostResponse postResponse = postMapper.toPostResponse(post);
            postResponse.setCreated(dateTimeFormatter.formatDateTime(post.getCreatedDate()));
            postResponse.setUsername(username);
            return postResponse;
        }).toList();
        return PageResponse.<PostResponse>builder()
                .currentPage(page)
                .pageSize(pageData.getSize())
                .totalPages(pageData.getTotalPages())
                .totalElements(pageData.getTotalElements())
                .data(postList)
                .build();
    }
}
