package com.hti.service;

import com.hti.request.SignupProfileRequest;
import com.hti.response.SignupStatusResponse;
import com.hti.response.UserResponse;

public interface UserService {

    UserResponse createDraft(SignupProfileRequest request);

    UserResponse getUser(Long userId);

    UserResponse updateProfile(Long userId, SignupProfileRequest request);

    void deleteDraft(Long userId);

    SignupStatusResponse getStatus(Long userId);
}
