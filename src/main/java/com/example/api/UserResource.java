package com.example.api;

import com.example.models.User;
import com.example.service.UserService;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/me")
@Produces(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    private UserService userService;

    @GET
    public Response info() {
        Long userId = 1L;
        User user = userService.findById(userId);
        UserMeResponse response = new UserMeResponse(user);
        return Response.ok(response).build();
    }

    public static class UserMeResponse {
        private User user;

        public UserMeResponse(User user) {
            this.user = user;
        }

        @JsonProperty("id")
        public Long getId() {
            return user.getId();
        }

        @JsonProperty("name")
        public String getName() {
            return user.getName();
        }
    }
}