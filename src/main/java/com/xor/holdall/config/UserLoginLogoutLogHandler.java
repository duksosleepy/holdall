package com.xor.holdall.config;

import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.holdall.data.model.user.UserLogDataAction;
import com.xor.holdall.data.model.user.UserLoginLogoutLogData;
import com.xor.holdall.data.repository.user.UserLoginLogoutLogDataRepository;
import com.xor.vaadinstarter.config.security.handlers.AppAuthenticationSuccessHandler;
import com.xor.vaadinstarter.config.security.handlers.AppLogoutSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class UserLoginLogoutLogHandler {

    public UserLoginLogoutLogHandler(AppAuthenticationSuccessHandler authenticationSuccessHandler,
                                     AppLogoutSuccessHandler logoutSuccessHandler,
                                     UserLoginLogoutLogDataRepository repository) {
        authenticationSuccessHandler.addLoginSuccessListener(user -> {
            if (Objects.nonNull(user)) {
                repository.save(createLogData(UserLogDataAction.LOGIN, user));
            }
        });

        logoutSuccessHandler.addLogoutSuccessListener(user -> {
            if (Objects.nonNull(user)) {
                repository.save(createLogData(UserLogDataAction.LOGOUT, user));
            }
        });
    }

    private UserLoginLogoutLogData createLogData(UserLogDataAction action, AppUser user) {
        UserLoginLogoutLogData userLoginLogoutLogData = new UserLoginLogoutLogData();
        userLoginLogoutLogData.setLogDate(LocalDateTime.now());
        userLoginLogoutLogData.setUser(user);
        userLoginLogoutLogData.setAction(action);

        return userLoginLogoutLogData;
    }
}
