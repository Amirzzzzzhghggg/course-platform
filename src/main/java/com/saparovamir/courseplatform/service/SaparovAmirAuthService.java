package com.saparovamir.courseplatform.service;

import com.saparovamir.courseplatform.dto.SaparovAmirAuthResponse;
import com.saparovamir.courseplatform.dto.SaparovAmirUserLoginRequest;
import com.saparovamir.courseplatform.dto.SaparovAmirUserRegisterRequest;

public interface SaparovAmirAuthService {
    SaparovAmirAuthResponse register(SaparovAmirUserRegisterRequest request);

    SaparovAmirAuthResponse login(SaparovAmirUserLoginRequest request);
}

