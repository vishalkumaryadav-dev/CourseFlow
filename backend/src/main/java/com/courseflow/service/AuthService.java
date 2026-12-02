package com.courseflow.service;

import com.courseflow.dto.*;
import com.courseflow.entity.EmailVerificationToken;
import com.courseflow.entity.PlatformAuditLog;
import com.courseflow.entity.ProfileChangeRequest;
import com.courseflow.entity.ProfileChangeStatus;
import com.courseflow.entity.Role;
import com.courseflow.entity.User;
import com.courseflow.exception.BusinessRuleException;
import com.courseflow.exception.ConflictException;
import com.courseflow.exception.ResourceNotFoundException;
import com.courseflow.repository.EmailVerificationTokenRepository;
import com.courseflow.repository.PlatformAuditLogRepository;
import com.courseflow.repository.ProfileChangeRequestRepository;
import com.courseflow.repository.UserRepository;
import com.courseflow.security.CustomUserDetails;
import com.courseflow.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AuthService {

    private static final SecureRandom OTP_RANDOM = new SecureRandom();
    private static final long OTP_TTL_MINUTES = 10;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final PlatformAuditLogRepository auditLogRepository;
    private final ProfileChangeRequestRepository profileChangeRequestRepository;
    private final EmailNotificationService emailNotificationService;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final boolean requireEmailVerification;

    @Autowired
    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider,
            PlatformAuditLogRepository auditLogRepository,
            ProfileChangeRequestRepository profileChangeRequestRepository,
            EmailNotificationService emailNotificationService,
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            @Value("${app.auth.require-email-verification:true}") boolean requireEmailVerification) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.auditLogRepository = auditLogRepository;
        this.profileChangeRequestRepository = profileChangeRequestRepository;
        this.emailNotificationService = emailNotificationService;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.requireEmailVerification = requireEmailVerification;
    }

    /**
     * Public registration always creates a LEARNER account.
     */
    @Transactional
    public AuthResponse registerLearner(RegisterRequest request) {
        if (requireEmailVerification) {
            throw new BusinessRuleException("Email verification is required. Please verify your email with the 6-digit OTP code.");
        }
        String normalizedEmail = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        User user = new User(
                request.getName().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.getPassword()),
                Role.LEARNER
        );
        User saved = userRepository.save(user);

        String token = jwtTokenProvider.generateToken(saved.getId(), saved.getEmail(), saved.getRole());
        return new AuthResponse(token, UserResponse.from(saved));
    }

    @Transactional
    public void sendRegistrationOtp(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }
        if (!emailNotificationService.isMailEnabled()) {
            throw new BusinessRuleException("Email verification is required, but SMTP email is not configured on the server. Please configure MAIL_ENABLED=true and SMTP settings.");
        }

        String otp = String.format("%06d", OTP_RANDOM.nextInt(1_000_000));
        String otpHash = passwordEncoder.encode(otp);
        String passwordHash = passwordEncoder.encode(request.getPassword());
        Instant expiresAt = Instant.now().plus(OTP_TTL_MINUTES, ChronoUnit.MINUTES);

        EmailVerificationToken token = emailVerificationTokenRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .orElseGet(EmailVerificationToken::new);
        token.setEmail(normalizedEmail);
        token.setName(request.getName().trim());
        token.setPasswordHash(passwordHash);
        token.setOtpHash(otpHash);
        token.setExpiresAt(expiresAt);
        emailVerificationTokenRepository.save(token);

        boolean sent = emailNotificationService.sendRegistrationOtpEmail(normalizedEmail, request.getName().trim(), otp);
        if (!sent) {
            throw new BusinessRuleException("Unable to send verification email. Please check the email address and try again.");
        }
    }

    @Transactional
    public AuthResponse verifyRegistrationOtp(VerifyOtpRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        EmailVerificationToken token = emailVerificationTokenRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() -> new BusinessRuleException("No pending verification found for this email. Please request a new code."));

        if (token.getExpiresAt().isBefore(Instant.now())) {
            emailVerificationTokenRepository.delete(token);
            throw new BusinessRuleException("Verification code has expired. Please request a new one.");
        }

        if (!passwordEncoder.matches(request.getOtp().trim(), token.getOtpHash())) {
            throw new BusinessRuleException("Invalid verification code.");
        }

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            emailVerificationTokenRepository.delete(token);
            throw new ConflictException("An account with this email already exists.");
        }

        User user = new User(
                token.getName(),
                normalizedEmail,
                token.getPasswordHash(),
                Role.LEARNER
        );
        User saved = userRepository.save(user);
        emailVerificationTokenRepository.delete(token);

        auditLogRepository.save(new PlatformAuditLog(
                saved, "LEARNER_REGISTERED", "ACCOUNT", saved.getId(),
                "Verified email and registered learner: " + saved.getEmail()));

        String jwt = jwtTokenProvider.generateToken(saved.getId(), saved.getEmail(), saved.getRole());
        return new AuthResponse(jwt, UserResponse.from(saved));
    }

    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.getEmail());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, UserResponse.from(user));
    }

    public UserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (user.getRole() != Role.ADMIN) {
            throw new BusinessRuleException("Only administrators can update profile details directly. Please submit a profile change request.");
        }
        String normalizedEmail = normalizeEmail(request.getEmail());
        if (!user.getEmail().equalsIgnoreCase(normalizedEmail)
                && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        user.setName(request.getName().trim());
        user.setEmail(normalizedEmail);
        user = userRepository.save(user);

        auditLogRepository.save(new PlatformAuditLog(
                user, "PROFILE_UPDATED", "ACCOUNT", user.getId(),
                "Updated profile for " + user.getEmail()));

        return UserResponse.from(user);
    }

    @Transactional
    public ProfileChangeRequestResponse requestProfileChange(Long userId, ProfileChangeRequestCreateDto request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (profileChangeRequestRepository.existsByUserIdAndStatus(userId, ProfileChangeStatus.PENDING)) {
            throw new ConflictException("You already have a pending profile change request.");
        }

        String requestedName = request.getRequestedName().trim();
        String requestedEmail = normalizeEmail(request.getRequestedEmail());
        if (requestedName.equals(user.getName()) && requestedEmail.equalsIgnoreCase(user.getEmail())) {
            throw new BusinessRuleException("Requested name or email must be different from your current details.");
        }

        if (!user.getEmail().equalsIgnoreCase(requestedEmail)
                && userRepository.existsByEmailIgnoreCase(requestedEmail)) {
            throw new ConflictException("An account with this email already exists.");
        }

        String reason = request.getReason() != null ? request.getReason().trim() : null;
        ProfileChangeRequest changeRequest = new ProfileChangeRequest(
                user,
                user.getName(),
                user.getEmail(),
                requestedName,
                requestedEmail,
                reason
        );
        changeRequest = profileChangeRequestRepository.save(changeRequest);

        auditLogRepository.save(new PlatformAuditLog(
                user,
                "PROFILE_CHANGE_REQUESTED",
                "PROFILE_CHANGE_REQUEST",
                changeRequest.getId(),
                "Requested profile change from " + user.getEmail() + " to " + requestedEmail));

        return ProfileChangeRequestResponse.from(changeRequest);
    }

    @Transactional(readOnly = true)
    public List<ProfileChangeRequestResponse> getMyProfileChangeRequests(Long userId) {
        return profileChangeRequestRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(ProfileChangeRequestResponse::from)
                .toList();
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessRuleException("Current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        auditLogRepository.save(new PlatformAuditLog(
                user, "PASSWORD_CHANGED", "ACCOUNT", user.getId(),
                "Password changed by " + user.getEmail()));

        emailNotificationService.sendPasswordChangedEmail(user.getEmail(), user.getName());
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
