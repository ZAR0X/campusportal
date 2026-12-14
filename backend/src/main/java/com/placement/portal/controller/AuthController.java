package com.placement.portal.controller;

import com.placement.portal.entity.Session;
import com.placement.portal.entity.User;
import com.placement.portal.exception.ApiException;
import com.placement.portal.repository.SessionRepository;
import com.placement.portal.repository.UserRepository;
import com.placement.portal.security.AuthInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    static final Set<String> BRANCHES = Set.of("CSE", "IT", "ECE", "MECH");
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
    private static final SecureRandom RANDOM = new SecureRandom();
    // Compared against when the email is unknown, so both cases take the same time
    private static final String DUMMY_HASH = ENCODER.encode("dummy-password");

    private final UserRepository users;
    private final SessionRepository sessions;
    private final int sessionHours;

    public AuthController(UserRepository users, SessionRepository sessions,
                          @Value("${portal.session-hours}") int sessionHours) {
        this.users = users;
        this.sessions = sessions;
        this.sessionHours = sessionHours;
    }

    @PostMapping("/register")
    public ResponseEntity<User> register(@RequestBody Map<String, String> body) {
        String name = trim(body.get("name"));
        String email = trim(body.get("email")).toLowerCase();
        String password = body.getOrDefault("password", "");
        String branch = trim(body.get("branch"));

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || branch.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "All fields are required");
        }
        if (name.length() > 100) throw new ApiException(HttpStatus.BAD_REQUEST, "Name is too long");
        if (!EMAIL.matcher(email).matches() || email.length() > 150) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Enter a valid email");
        }
        if (password.length() < 6 || password.length() > 72) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must be 6 to 72 characters");
        }
        if (!BRANCHES.contains(branch)) throw new ApiException(HttpStatus.BAD_REQUEST, "Unknown branch");
        if (users.existsByEmail(email)) throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(ENCODER.encode(password));   // stored as a BCrypt hash
        user.setBranch(branch);
        user.setRole("STUDENT");                      // only students can self-register
        return ResponseEntity.status(HttpStatus.CREATED).body(users.save(user));
    }

    /** Checks the password hash and starts a session. Returns {token, user}. */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        String email = trim(body.get("email")).toLowerCase();
        String password = body.getOrDefault("password", "");

        User user = users.findByEmail(email).orElse(null);
        boolean ok = ENCODER.matches(password, user != null ? user.getPassword() : DUMMY_HASH);
        if (user == null || !ok) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }

        sessions.deleteByExpiresAtBefore(LocalDateTime.now());   // housekeeping
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        Session session = new Session();
        session.setToken(HexFormat.of().formatHex(bytes));
        session.setUser(user);
        session.setExpiresAt(LocalDateTime.now().plusHours(sessionHours));
        sessions.save(session);

        return Map.of("token", session.getToken(), "user", user);
    }

    /** The logged-in user, read from the database. Pages use this instead of trusting localStorage. */
    @GetMapping("/me")
    public User me(HttpServletRequest request) {
        return (User) request.getAttribute(AuthInterceptor.CURRENT_USER);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String header) {
        sessions.deleteById(header.substring(7).trim());
        return ResponseEntity.noContent().build();
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
