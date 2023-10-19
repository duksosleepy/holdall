package com.xor.holdall.endpoint;

import com.fasterxml.jackson.annotation.JsonView;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.model.user.service.AppUserService;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.service.FilterableCrudService;
import com.xor.groundwork.springboot.rest.JsonDataView;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.config.AppMailSenderHelper;
import com.xor.holdall.data.model.user.ForgotPasswordDetails;
import com.xor.holdall.data.model.user.UpdatePasswordData;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.repository.customer.BusinessRepository;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.user.ForgotPasswordDetailsRepository;
import com.xor.holdall.data.repository.warehouse.WarehouseRepository;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.StarterConstants;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.security.core.userdetails.UserDetails;

import javax.annotation.Nullable;
import javax.annotation.security.PermitAll;
import javax.annotation.security.RolesAllowed;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;

@Endpoint
@PermitAll
public class UserInfoEndpoint extends AbstractEntityFilterableCrudEndpoint<AppUser, String> implements HasLogger {
    private final AppUserService appUserService;
    private final AppUserDataRepository repo;
    private final AppMailSenderHelper userMailSender;
    private final CustomerRepository customerRepo;
    private final BusinessRepository businessRepo;
    private final ForgotPasswordDetailsRepository forgotPasswordDetailsRepository;

    private final WarehouseRepository warehouseRepository;

    public UserInfoEndpoint(AppUserService appUserService, AppUserDataRepository userRepo,
                            AppMailSenderHelper optMailSender,
                            CustomerRepository customerRepo, BusinessRepository businessRepo,
                            ForgotPasswordDetailsRepository forgotPasswordDetailsRepository,
                            WarehouseRepository warehouseRepository) {
        this.appUserService = appUserService;
        this.repo = userRepo;
        this.customerRepo = customerRepo;
        this.businessRepo = businessRepo;
        this.userMailSender = optMailSender;
        this.forgotPasswordDetailsRepository = forgotPasswordDetailsRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Override
    protected FilterableCrudService<AppUser, String> getService() {
        return FilterableCrudService.createService(repo);
    }

    @Nonnull
    @AnonymousAllowed
    public boolean isPasswordExpired(String username) {
        var user = repo.findByUsername(username);
        if (Objects.isNull(user)) {
            return false;
        }

        var customer = customerRepo.findByUserAccountId(user.getId());

        if (customer != null) {
            boolean expired = customer.getPasswordExpired();
            if (expired) {
                try {
                    this.sendPasswordRecoveryMail(username);
                } catch (NoSuchAlgorithmException e) {
                    logError("Exception while sending recovery mail > " + e.getMessage());
                }

                return expired;
            }
        }

        return false;
    }

    @Nonnull
    @AnonymousAllowed
    public boolean isContactNoUnique(String contactNo, Long id) {
        var users = repo.findByMobileNo(contactNo);
        if (CollectionUtils.isNotEmpty(users)) {
            return users.get(0).getId().equals(id);
        }

        return true;
    }

    @Nonnull
    @AnonymousAllowed
    public boolean isUserNameUnique(String username, Long id) {
        var user = repo.findByUsername(username);
        return user == null || user.getId().equals(id);
    }

    @Nonnull
    @AnonymousAllowed
    public boolean isEmailRegistered(String username) {
        var user = repo.findByUsername(username);
        return user != null;
    }

    @Nonnull
    @AnonymousAllowed
    public boolean sendPasswordRecoveryMail(@Nonnull String username) throws NoSuchAlgorithmException {
        var user = repo.findByUsername(username);

        ForgotPasswordDetails details = new ForgotPasswordDetails();
        details.setForUser(user);
        details.setUserToken(CommonUtils
                .toHexString(CommonUtils.getSHA(user.getUsername() + Calendar.getInstance().getTimeInMillis())));
        ForgotPasswordDetails saved = forgotPasswordDetailsRepository.save(details);
        String url = StarterConstants.APP_URL + "recover-password/" + saved.getUserToken();
        new Thread(() -> {
            userMailSender.sendPasswordRecoveryMail(user.getName(), url, user.getUsername());
        }).start();

        return true;
    }

    @Nonnull
    @AnonymousAllowed
    public OperationResult<ForgotPasswordDetails> getRecoveryDetailsMail(@Nonnull String token) {
        ForgotPasswordDetails findByUserToken = forgotPasswordDetailsRepository.findByUserToken(token);
        if (findByUserToken == null) {
            return OperationResult.error("Invalid link");
        }

        if (findByUserToken.getExpirationDate().isBefore(LocalDateTime.now())) {
            return OperationResult.error("Link expired");
        }

        if (!findByUserToken.getValidLink()) {
            return OperationResult.error("Invalid link");
        }

        return OperationResult.ok(findByUserToken);
    }

    @Nullable
    @AnonymousAllowed
    public ForgotPasswordDetails getForgotPasswordDetails(@Nonnull Long id) {
        return forgotPasswordDetailsRepository.findById(id).orElse(null);
    }

    @Nonnull
    @AnonymousAllowed
    public OperationResult<String> updatePassword(@Nonnull UpdatePasswordData data) {
        ForgotPasswordDetails findByUserToken = forgotPasswordDetailsRepository.findByUserToken(data.getToken());
        if (findByUserToken == null) {
            return OperationResult.error("Invalid link");
        }

        if (findByUserToken.getExpirationDate().isBefore(LocalDateTime.now())) {
            return OperationResult.error("Link expired");
        }

        if (!findByUserToken.getValidLink()) {
            return OperationResult.error("Invalid link");
        }

        var user = findByUserToken.getForUser();
        user.setPassword(data.getPassword());
        var customer = customerRepo.findByUserAccountId(user.getId());
        if (Objects.nonNull(customer)) {
            customer.setPasswordExpired(false);
        }

        appUserService.updatePassword(user);

        var foundRequests = forgotPasswordDetailsRepository.findByForUserId(user.getId());

        foundRequests.forEach(request -> {
            request.setValidLink(false);
            forgotPasswordDetailsRepository.save(request);
        });

        return OperationResult.ok("");
    }

    @Nonnull
    @AnonymousAllowed
    public String sendOTPMail(@Nonnull String name, @Nonnull String username) {
        String otp = EComAppUtils.generateOTP(4);
        new Thread(() -> {
            userMailSender.sendOTPMail(name, username, otp);
        }).start();

        return otp;
    }

    @Nonnull
    @AnonymousAllowed
    public boolean isUserLoggedIn() {
        return GWSecurityUtils.isUserLoggedIn();
    }

    @Nonnull
    @PermitAll
    @JsonView({JsonDataView.CompleteData.class})
    public AppUser getCurrentUserInfo() {
        return repo.findById(GWSecurityUtils.getCurrentAppUser().getId()).orElse(null);
    }

    @Nonnull
    @PermitAll
    @JsonView({JsonDataView.CompleteData.class})
    public Customer getCurrentCustomerInfo() {
        return customerRepo.findByUserAccountId(GWSecurityUtils.getCurrentAppUser().getId());
    }

    @Nonnull
    @PermitAll
    public boolean isCurrentUserInRole(String role) {
        return GWSecurityUtils.isCurrentUserInRole(role);
    }

    @Nonnull
    @PermitAll
    public String getUsername() {
        return GWSecurityUtils.getUsername();
    }

    @Nonnull
    @PermitAll
    public UserDetails getCurrentUser() {
        return GWSecurityUtils.getCurrentUser();
    }

    @Nonnull
    @PermitAll
    public boolean isCurrentUserBusinessOwner() {
        return getCurrentBusinessInfo() != null;
    }

    @Nonnull
    @PermitAll
    public Business getCurrentBusinessInfo() {
        return businessRepo.findByBusinessAdminId(GWSecurityUtils.getCurrentAppUser().getId());
    }

    @Nonnull
    @PermitAll
    public boolean isCurrentUserCustomer() {
        var user = getCurrentUserInfo();
        var customer = customerRepo.findByUserAccountId(user.getId());
        return Objects.nonNull(customer);
    }

    @Nonnull
    @PermitAll
    @JsonView({JsonDataView.CompleteData.class})
    public Customer getCurrentIndividualInfo() {
        return customerRepo.findById(GWSecurityUtils.getCurrentAppUser().getId()).orElse(null);
    }

    @Nonnull
    @PermitAll
    public boolean isCurrentUserHasRole(String role) {
        return GWSecurityUtils.isCurrentUserHasRole(role);
    }

    @Nonnull
    @PermitAll
    public boolean isCurrentUserHasAnyRole(List<String> roles) {
        return GWSecurityUtils.isCurrentUserHasAnyRole(roles.toArray(new String[roles.size()]));
    }

    @Nonnull
    @PermitAll
    public boolean isCurrentUserHavePrivileged(String privilege) {
        return GWSecurityUtils.isCurrentUserHavePrivileged(privilege);
    }

    @Nonnull
    @AnonymousAllowed
    public List<@Nonnull SystemUserDefaultRoles> getCustomerRoles() {
        return Arrays.asList(SystemUserDefaultRoles.ROLE_CUSTOMER);
    }

    @Nonnull
    @RolesAllowed({SystemUserDefaultRoles.STR_ROLE_ADMIN, SystemUserDefaultRoles.STR_ROLE_EDITOR,
            SystemUserDefaultRoles.STR_ROLE_CONTRIBUTOR, SystemUserDefaultRoles.STR_ROLE_VIEWER})
    public AppUser findUserById(@Nonnull Long id) {
        return appUserService.findById(id).orElse(null);
    }
}