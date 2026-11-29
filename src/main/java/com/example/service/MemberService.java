package com.example.service;

import com.example.ext.http.ApiClient;
import com.example.ext.http.ApiGetRequest;
import com.example.ext.http.ApiResponse;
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
        ApiGetRequest request = ApiGetRequest.of("http://example.com");
        try {
            ApiResponse<MemberResponse> response = apiClient.request(request, MemberResponse.class);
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
