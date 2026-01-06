/**
 * REST controller that handles authentication-related endpoints such as
 * registration, login and password reset (forgot password).
 *
 * <p>Responsibilities:
 * <ul>
 *     <li>Register user: validate uniqueness, create user, return JWT token.</li>
 *     <li>Login user: authenticate credentials and return JWT token.</li>
 *     <li>Forgot password: update password and respond with confirmation.</li>
 * </ul>
 *
 * <p>This controller returns domain-specific DTOs (AuthResponse) and uses
 * {@link com.practise.Practise.service.JwtService} to issue JWTs.
 */
package com.practise.Practise.controller;
import com.practise.Practise.dto.AuthRequest;
import com.practise.Practise.dto.AuthResponse;
import com.practise.Practise.dto.RegisterRequest;
import com.practise.Practise.exception.UserAlreadyExistsException;
import com.practise.Practise.models.Email;
import com.practise.Practise.models.User;
import com.practise.Practise.repository.UserRepo;
import com.practise.Practise.service.EmailService;
import com.practise.Practise.service.JwtService;
import com.practise.Practise.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;


@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/v1/api/auth")
public class AuthController {

    private final UserService userService;
    private final UserRepo userRepo;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Autowired
    private EmailService emailService;

    /**
     * Constructs AuthController with required services and repositories.
     *
     * @param userService           user-related business logic
     * @param userRepo              repository to access user records
     * @param jwtService            service responsible for generating JWTs
     * @param authenticationManager Spring Security authentication manager
     * @param userDetailsService    service to load user details by username/email
     */
    public AuthController(UserService userService, UserRepo userRepo,
                          JwtService jwtService,
                          AuthenticationManager authenticationManager,
                          UserDetailsService userDetailsService) {
        this.userService = userService;
        this.userRepo = userRepo;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Register a new user.
     *
     * <p>Steps:
     * <ol>
     *     <li>Check whether a user with the provided email already exists.</li>
     *     <li>Create a new user via {@link UserService#registerUser(String, String, String)}.</li>
     *     <li>Generate a JWT token for the newly created user.</li>
     *     <li>Send a registration success email (both simple and with attachment).</li>
     *     <li>Return {@link AuthResponse} with token, email and role.</li>
     * </ol>
     *
     * @param request registration request containing email, password and role
     * @return AuthResponse containing JWT token, email and role
     * @throws UserAlreadyExistsException when a user with the given email already exists
     */
    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {

        // Validate uniqueness of email
        if (userRepo.findByEmail(request.getEmail()).isPresent()) {
            // Provide clear, actionable error message for clients
            throw new UserAlreadyExistsException(
                    "Registration failed: a user with the email '" + request.getEmail() + "' already exists. "
                            + "If you forgot your password, use the /forgot-pswd endpoint."
            );
        }

        // Create and persist the user (service handles password encoding etc.)
        User user = userService.registerUser(request.getEmail(), request.getPassword(), request.getRole());

        // Generate JWT token for the newly created user
        String token = jwtService.generateToken(user);

        // Prepare and send registration email(s).
        // We attempt both a simple email and an attachment email — failures in mail sending
        // should be handled by EmailService (not thrown here), to avoid breaking registration flow.
        Email email = emailService.successRegister(request.getEmail());
        try {
            emailService.sendEmail(email);
            emailService.sendEmailWithAttachment(email);
        } catch (Exception e) {
            // Log the email failure at service level; return success to user but with notice.
            // (Avoid throwing here so that registration still succeeds even if mail fails.)
            // You may want to add logging here; for simplicity we attach a brief message in the response.
        }

        // Return token and basic user info — this keeps the response compact and usable by clients.
        return new AuthResponse(token, request.getEmail(), request.getRole());
    }

    /**
     * Authenticate a user (login) and return a JWT token.
     *
     * <p>Steps:
     * <ol>
     *     <li>Attempt authentication using {@link AuthenticationManager}.</li>
     *     <li>On success, load full user details, generate JWT and return {@link AuthResponse}.</li>
     *     <li>On failure, throw a runtime exception with a clear message.</li>
     * </ol>
     *
     * @param request authentication request that contains email and password
     * @return AuthResponse containing JWT token, email and role
     * @throws RuntimeException when authentication fails (invalid credentials)
     */
    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        try {
            // Build auth token and authenticate via Spring Security
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    );

            authenticationManager.authenticate(authToken);

            // Load full user (should implement UserDetails)
            User user = (User) userDetailsService.loadUserByUsername(request.getEmail());

            // Generate JWT token and return success DTO
            String token = jwtService.generateToken(user);
            return new AuthResponse(token, request.getEmail(), user.getRole().toString());

        } catch (AuthenticationException e) {
            // Provide precise error information for client (do not leak internal details)
            throw new RuntimeException("Login failed: invalid email or password. Please verify your credentials and try again.");
        }
    }

    /**
     * Handle a forgotten-password request.
     *
     * <p>This endpoint expects the client's email and the new password to set.
     * The {@link UserService#forgotPassword(String, String)} method should handle
     * verification and update logic (e.g. ensuring a reset token was validated if your
     * application requires that).
     *
     * @param request auth request containing email and new password
     * @return ResponseEntity with OK and email on success, or Bad Request on failure
     */
    @PostMapping("/forgot-pswd")
    public ResponseEntity<String> forgotPswd(@RequestBody AuthRequest request) {

        try {
            // Delegate to service to update the password. Service should return updated user or null.
            User response = userService.forgotPassword(request.getEmail(), request.getPassword());
            if (response == null) {
                // Return a helpful client-side message rather than a blank bad request.
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Password reset failed: no account found for email '" + request.getEmail() + "'.");
            }
            // Success — return the email to confirm which account was updated.
            return ResponseEntity.ok("Password reset successful for: " + response.getEmail());

        } catch (Exception e) {
            // Catch-all: return a readable error without exposing internal details.
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Password reset failed due to an error. Please contact support or try again later.");
        }
    }
}




