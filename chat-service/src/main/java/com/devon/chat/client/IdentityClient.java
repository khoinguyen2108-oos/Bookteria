package com.devon.chat.client;


import com.devon.chat.dto.ApiResponse;
import com.devon.chat.dto.request.IntrospectRequest;
import com.devon.chat.dto.response.IntrospectResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "identity-service", url = "${app.service.identity.url}")
public interface IdentityClient {

    @PostMapping("/auth/introspect")
    ApiResponse<IntrospectResponse> introspect(@RequestBody IntrospectRequest request);
}
