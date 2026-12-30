package com.wu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wu.domain.Users;
import com.wu.dto.auth.LoginRequestDto;
import com.wu.dto.auth.RegisterRequestDto;
import com.wu.exception.BusinessException;
import com.wu.mapper.UsersMapper;
import com.wu.service.AuthService;
import com.wu.service.GuestCleanup;
import com.wu.service.StarterLedger;
import com.wu.util.ErrorEnum;
import com.wu.vo.LoginVo;
import jakarta.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final int NOT_DELETED = 0;
    private static final Duration TOKEN_VALID_TIME = Duration.ofHours(2);

    @Resource
    private UsersMapper usersMapper;

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private JwtEncoder jwtEncoder;

    @Resource
    private StarterLedger starter;

    @Resource
    private ObjectProvider<GuestCleanup> cleanup;

    @Override
    @Transactional
    public void register(RegisterRequestDto request) {
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(ErrorEnum.PARAM_ERROR, "密码不能超过72字节");
        }
        Users user = new Users();
        user.setUsername(request.getUsername());
        // 只存 BCrypt 算出来的哈希，不存原密码
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        try {
            usersMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 不先查再写，直接靠 username 的唯一索引判断，两个人同时注册同一个名字也不会出错
            throw new BusinessException(ErrorEnum.BUSINESS_ERROR, "用户名已存在");
        }
        if (request.isInitializeLedger()) {
            starter.initialize(user.getId(), false);
        }
    }

    @Override
    @Transactional
    public LoginVo demo() {
        cleanup.ifAvailable(GuestCleanup::removeExpired);
        Users user = new Users();
        user.setUsername("guest-" + UUID.randomUUID());
        // 体验用户没有密码登录入口，只能使用这次签发的两小时令牌。
        user.setPasswordHash("!guest");
        usersMapper.insert(user);
        starter.initialize(user.getId(), true);
        return new LoginVo(createToken(user.getId()));
    }

    @Override
    public LoginVo login(LoginRequestDto request) {
        Users user = usersMapper.selectOne(new LambdaQueryWrapper<Users>()
                .eq(Users::getUsername, request.getUsername())
                .eq(Users::getIsDelete, NOT_DELETED));
        // 用户不存在和密码错误返回同一句话，这样别人试不出哪些用户名存在
        if (user == null || "!guest".equals(user.getPasswordHash())
                || request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72
                || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ErrorEnum.UNAUTHORIZED, "用户名或密码错误");
        }
        return new LoginVo(createToken(user.getId()));
    }

    private String createToken(Long userId) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .claim("userId", userId)
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_VALID_TIME))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
