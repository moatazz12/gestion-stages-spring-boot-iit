package com.iit.stages.dto;

/**
 * DTO de réponse retourné après une authentification JWT réussie.
 */
public class AuthResponseDTO {

    private String token;
    private String type = "Bearer";
    private long expiresIn;
    private UserInfoDTO user;

    public AuthResponseDTO() {
    }

    public AuthResponseDTO(String token, long expiresIn, UserInfoDTO user) {
        this.token = token;
        this.type = "Bearer";
        this.expiresIn = expiresIn;
        this.user = user;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    public UserInfoDTO getUser() {
        return user;
    }

    public void setUser(UserInfoDTO user) {
        this.user = user;
    }
}
