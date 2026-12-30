package com.wu.service;

import com.wu.dto.auth.LoginRequestDto;
import com.wu.dto.auth.RegisterRequestDto;
import com.wu.vo.LoginVo;

public interface AuthService {

    void register(RegisterRequestDto request);

    LoginVo login(LoginRequestDto request);

    LoginVo demo();
}
