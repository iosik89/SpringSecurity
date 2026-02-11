package com.itk.service;

import com.itk.model.dto.ReqRes;
import com.itk.model.entities.User;
import com.itk.model.repository.UserRepository;
import com.itk.util.JWTUtils;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JWTUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    /**
     * Регистрация нового пользователя
     */
    @Transactional
    public ReqRes signUp(ReqRes registrationRequest) {
        //response
        ReqRes resp = new ReqRes();

        if (userRepository.existsByEmail(registrationRequest.getEmail())) {
            resp.setStatusCode(400);
            resp.setError("Этот Email уже занят");
            return resp;
        }
        try {
            User user = new User();
            user.setEmail(registrationRequest.getEmail());
            user.setPassword(passwordEncoder.encode(registrationRequest.getPassword()));
            user.setUsername(registrationRequest.getUsername());
            user.setRole(registrationRequest.getRole());

            User savedUser = userRepository.save(user);
            if (savedUser.getId() > 0) {
                resp.setOurUser(savedUser);
                resp.setMessage("Пользователь успешно сохранен");
                resp.setStatusCode(200);

                logger.info("Пользователь {} успешно сохранён", savedUser.getUsername());
            }
        } catch (Exception e) {
            resp.setStatusCode(500);
            resp.setError(e.getMessage());
        }
        return resp;
    }

    /**
     * Вход в систему
     */
    public ReqRes signIn(ReqRes signinRequest) {
        ReqRes response = new ReqRes();
        User user = userRepository.findByEmail(signinRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
        if(user != null && !user.isAccountNonLocked()){
            response.setStatusCode(403);
            response.setError("Аккаунт заблокирован. Обратитесь к администратору.");
            return response;
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(signinRequest.getEmail(), signinRequest.getPassword()));

            if (user != null) {
                user.setFailedAttempts(0);
                String jwt = jwtUtils.generateToken(user);
                var refreshToken = jwtUtils.generateRefreshToken(new HashMap<>(), user);
                userRepository.save(user);

                response.setStatusCode(200);
                response.setToken(jwt);
                response.setRefreshToken(refreshToken);
                response.setExpirationTime("refreshToken - 24h");
                response.setMessage("Успешный вход");
                response.setRole(user.getRole());
                logger.info("Успешный вход {}", user.getUsername());
            }
        } catch (Exception e) {
            if (user != null) {
                int currentAttempts = user.getFailedAttempts() + 1;
                user.setFailedAttempts(currentAttempts);

                if (currentAttempts >= 5) {
                    user.setAccountNonLocked(false);
                    response.setError("Превышено количество попыток. Аккаунт заблокирован.");
                    logger.info("Превышено количество попыток. Аккаунт заблокирован.");
                } else {
                    response.setError("Неверный пароль. Осталось попыток: " + (5 - currentAttempts));
                    logger.info("Неудачная попытка входа! Осталось попыток: {}", 5 - currentAttempts);
                }
                userRepository.save(user);
            } else {
                response.setError("Пользователь не найден");
            }
            response.setStatusCode(401);
        }
        return response;

    }

    /**
     * Обновление токена через Refresh Token
     */
    public ReqRes refreshToken(ReqRes refreshTokenRequest) {
        ReqRes response = new ReqRes();
        String email = jwtUtils.extractUsername(refreshTokenRequest.getRefreshToken());
        User user = userRepository.findByEmail(email).orElseThrow();

        if (jwtUtils.isTokenValid(refreshTokenRequest.getRefreshToken(), user)) {
            var jwt = jwtUtils.generateToken(user);
            response.setStatusCode(200);
            response.setToken(jwt);
            response.setRefreshToken(refreshTokenRequest.getRefreshToken());
            response.setMessage("Токен успешно обновлен");
        } else {
            response.setStatusCode(403);
            response.setMessage("Невалидный Refresh Token");
        }
        return response;
    }

    @Transactional
    public ReqRes unLockedUser(String email) {
        ReqRes response = new ReqRes();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

        if (user.isAccountNonLocked()) {
            response.setStatusCode(400);
            response.setError("Аккаунт уже разблокирован");
            return response;
        }

        user.setAccountNonLocked(true);
        user.setFailedAttempts(0);
        userRepository.save(user);

        response.setStatusCode(200);
        response.setMessage("Аккаунт успешно разблокирован");
        return response;
    }

}
