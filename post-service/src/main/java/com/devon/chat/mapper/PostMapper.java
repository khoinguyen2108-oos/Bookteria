package com.devon.chat.mapper;

import com.devon.chat.dto.response.PostResponse;
import com.devon.chat.entity.Post;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PostMapper {

    PostResponse toPostResponse(Post post);
}
