package LogisticaDoEvandro.service;

import LogisticaDoEvandro.dto.auth.LoginRequest;
import LogisticaDoEvandro.dto.auth.LoginResponse;
import LogisticaDoEvandro.dto.auth.LoginUserResponse;
import LogisticaDoEvandro.entity.User;
import LogisticaDoEvandro.exception.UnauthorizedException;
import LogisticaDoEvandro.security.JwtService;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthenticationService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        try {
            User authenticatedUser = (User) authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            ).getPrincipal();

            String token = jwtService.generateToken(
                    authenticatedUser.getUsername(),
                    Map.of(
                            "userId", authenticatedUser.getId(),
                            "name", authenticatedUser.getName()
                    )
            );

            return new LoginResponse(
                    token,
                    "Bearer",
                    jwtService.getExpirationSeconds(),
                    new LoginUserResponse(
                            authenticatedUser.getId(),
                            authenticatedUser.getName(),
                            authenticatedUser.getEmail()
                    )
            );
        } catch (BadCredentialsException exception) {
            throw new UnauthorizedException("INVALID_CREDENTIALS", "Email or password is invalid");
        } catch (AuthenticationException exception) {
            throw new UnauthorizedException("AUTHENTICATION_FAILED", "Authentication failed");
        }
    }
}
