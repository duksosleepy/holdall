package com.xor.holdall.data.repository.user;

import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.user.UserLoginLogoutLogData;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface UserLoginLogoutLogDataRepository extends GWPagingSortingAndSearchRepo<UserLoginLogoutLogData, Long> {
    List<UserLoginLogoutLogData> findAllByUserInAndLogDateBetween(Set<AppUser> users, LocalDateTime startDate, LocalDateTime endDate);
}
