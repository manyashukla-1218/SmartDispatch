package com.manya.smartdispatch;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record Credentials(@NotBlank @Size(min = 3, max = 40) String username,
                       @NotBlank @Size(min = 8, max = 72) String password) {}
    record Token(String token, String role) {}

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwt;

    public AuthController(UserRepository users, PasswordEncoder encoder, JwtEncoder jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Token register(@Valid @RequestBody Credentials c) {
        if (users.findByUsername(c.username()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
        return token(users.save(new AppUser(c.username(), encoder.encode(c.password()),
                AppUser.Role.DISPATCHER)));
    }

    @PostMapping("/login")
    public Token login(@Valid @RequestBody Credentials c) {
        return users.findByUsername(c.username())
                .filter(u -> encoder.matches(c.password(), u.getPasswordHash()))
                .map(this::token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Wrong username or password"));
    }

    private Token token(AppUser u) {
        var claims = JwtClaimsSet.builder()
                .subject(u.getUsername())
                .claim("role", u.getRole().name())
                .expiresAt(Instant.now().plus(2, ChronoUnit.HOURS))
                .build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return new Token(jwt.encode(JwtEncoderParameters.from(header, claims)).getTokenValue(),
                u.getRole().name());
    }
}
