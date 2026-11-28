package com.hti.service.impl;

import java.util.Optional;
import java.util.Set;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hti.entity.ResellerUser;
import com.hti.enums.DomainType;
import com.hti.enums.SignupStep;
import com.hti.enums.UserStatus;
import com.hti.exception.BadRequestException;
import com.hti.exception.InternalServerException;
import com.hti.exception.NotFoundException;
import com.hti.repository.PaymentTransactionRepository;
import com.hti.repository.ResellerUserRepository;
import com.hti.repository.UserNetworkConfigRepository;
import com.hti.repository.UserSubscriptionRepository;
import com.hti.request.SignupProfileRequest;
import com.hti.response.SignupStatusResponse;
import com.hti.response.UserResponse;
import com.hti.service.UserService;
import com.hti.util.OnboardingMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    /** Names that must never become a customer sub-domain. */
    private static final Set<String> RESERVED_USERNAMES = Set.of(
            "admin", "administrator", "root", "www", "mail", "smtp", "ftp", "api", "app", "portal",
            "support", "billing", "dashboard", "login", "signup", "ns1", "ns2", "test", "demo");

    private final ResellerUserRepository userRepository;
    private final UserSubscriptionRepository subscriptionRepository;
    private final UserNetworkConfigRepository networkRepository;
    private final PaymentTransactionRepository paymentRepository;
    private final OnboardingMapper mapper;

    @Override
    @Transactional
    public UserResponse createDraft(SignupProfileRequest request) {
        String username = normalizeUsername(request.getUsername());
        String email = normalizeEmail(request.getEmail());
        String mobile = request.getMobile().trim();

        // Same person coming back with the same details: resume the draft instead of failing.
        Optional<ResellerUser> existing = userRepository.findByUsernameAndEmailAndMobile(username, email, mobile);
        if (existing.isPresent()) {
            if (existing.get().getStatus() == UserStatus.DRAFT) {
                return mapper.toUserResponse(existing.get());
            }
            throw new BadRequestException("You are already registered. Please log in");
        }

        checkUnique(username, email, mobile, null);

        ResellerUser user = ResellerUser.builder()
                .username(username)
                .email(email)
                .mobile(mobile)
                .status(UserStatus.DRAFT)
                .build();
        return mapper.toUserResponse(saveUser(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUser(Long userId) {
        return mapper.toUserResponse(findUser(userId));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, SignupProfileRequest request) {
        ResellerUser user = findUser(userId);
        if (user.getStatus() != UserStatus.DRAFT) {
            throw new BadRequestException("Details cannot be changed after sign-up is complete");
        }

        String username = normalizeUsername(request.getUsername());
        String email = normalizeEmail(request.getEmail());
        String mobile = request.getMobile().trim();
        checkUnique(username, email, mobile, userId);

        boolean usernameChanged = !username.equals(user.getUsername());
        user.setUsername(username);
        user.setEmail(email);
        user.setMobile(mobile);
        ResellerUser saved = saveUser(user);

        // Default domain follows the username.
        if (usernameChanged) {
            networkRepository.findByUserId(userId)
                    .filter(n -> n.getDomainType() == DomainType.DEFAULT)
                    .ifPresent(n -> {
                        n.setDomainName(mapper.defaultDomain(username));
                        networkRepository.save(n);
                    });
        }
        return mapper.toUserResponse(saved);
    }

    @Override
    @Transactional
    public void deleteDraft(Long userId) {
        ResellerUser user = findUser(userId);
        if (user.getStatus() != UserStatus.DRAFT) {
            throw new BadRequestException("Only an incomplete sign-up can be deleted");
        }
        paymentRepository.deleteByUserId(userId);
        networkRepository.deleteByUserId(userId);
        subscriptionRepository.deleteByUserId(userId);
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public SignupStatusResponse getStatus(Long userId) {
        ResellerUser user = findUser(userId);
        boolean subscriptionDone = subscriptionRepository.findByUserId(userId).isPresent();
        boolean networkDone = networkRepository.findByUserId(userId).isPresent();
        boolean paymentDone = user.getStatus() != UserStatus.DRAFT;

        SignupStep next;
        String message;
        if (paymentDone) {
            next = SignupStep.COMPLETED;
            message = "Sign-up is complete";
        } else if (!subscriptionDone) {
            next = SignupStep.SUBSCRIPTION;
            message = "Please choose your plan to continue";
        } else if (!networkDone) {
            next = SignupStep.DOMAIN_IP;
            message = "Please choose your domain and IP to continue";
        } else {
            next = SignupStep.PAYMENT;
            message = "Please complete the payment to finish sign-up";
        }

        return SignupStatusResponse.builder()
                .userId(userId)
                .userStatus(user.getStatus())
                .profileDone(true)
                .subscriptionDone(subscriptionDone)
                .networkDone(networkDone)
                .paymentDone(paymentDone)
                .nextStep(next)
                .message(message)
                .build();
    }

    // ------------------------------------------------------------------ helpers

    private ResellerUser findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private ResellerUser saveUser(ResellerUser user) {
        try {
            return userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            // two requests with the same details at the same time
            throw new BadRequestException("Username, email or mobile is already registered");
        } catch (Exception e) {
            log.error("Failed to save user {}", user.getUsername(), e);
            throw new InternalServerException("Something went wrong. Please try again");
        }
    }

    private void checkUnique(String username, String email, String mobile, Long excludeUserId) {
        if (RESERVED_USERNAMES.contains(username)) {
            throw new BadRequestException("This username is not available");
        }
        if (isTaken(userRepository.findByUsername(username), excludeUserId)) {
            throw new BadRequestException("This username is already taken");
        }
        if (isTaken(userRepository.findByEmail(email), excludeUserId)) {
            throw new BadRequestException("This email is already registered");
        }
        if (isTaken(userRepository.findByMobile(mobile), excludeUserId)) {
            throw new BadRequestException("This mobile number is already registered");
        }
    }

    private boolean isTaken(Optional<ResellerUser> found, Long excludeUserId) {
        return found.isPresent() && !found.get().getId().equals(excludeUserId);
    }

    private String normalizeUsername(String username) {
        return username.trim().toLowerCase();
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
