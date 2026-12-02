package com.example.service;

import java.net.URI;
import java.net.http.HttpRequest;

import com.example.ext.http.ApiClient;
import com.example.ext.http.ApiResponse;
import com.example.ext.http.UriBuilder;
import com.example.models.Member;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;

@Dependent
public class MemberService {

    private final ApiClient apiClient;

    @Inject
    public MemberService(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public Member getMemberInfo(Long userId) {
        URI uri = UriBuilder.of("http://example.com").build();
        try {
            HttpRequest request = HttpRequest.newBuilder(uri).GET().build();
            ApiResponse response = apiClient.request(request);
            Member m = new Member();
            m.setId(1L);
            m.setName(response.getBody());
            return m;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static class MemberResponse {
        private Long id;
        private String point;

        public MemberResponse(Long id, String point) {
            this.id = id;
            this.point = point;
        }

        public Long getId() {
            return id;
        }

        public String getPoint() {
            return point;
        }

        public Member toMember() {
            Member member = new Member();
            member.setId(this.id);
            member.setName(this.point);
            return member;
        }
    }
}
