package LogisticaDoEvandro.dto.auth;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        LoginUserResponse user
) {
}
