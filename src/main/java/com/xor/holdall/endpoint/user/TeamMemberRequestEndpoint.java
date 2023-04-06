package com.xor.holdall.endpoint.user;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.utils.GWSecurityUtils;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.model.user.customer.business.TeamMemberRequest;
import com.xor.holdall.data.repository.customer.BusinessRepository;
import com.xor.holdall.data.service.user.TeamMemberRequestService;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;

import javax.annotation.security.PermitAll;
import java.util.ArrayList;
import java.util.List;

@Endpoint
public class TeamMemberRequestEndpoint {

    private final TeamMemberRequestService service;
    private final BusinessRepository businessRepo;

    public TeamMemberRequestEndpoint(TeamMemberRequestService service, BusinessRepository businessRepo) {
        this.service = service;
        this.businessRepo = businessRepo;
    }

    @PermitAll
    @Nonnull
    public OperationResult<TeamMemberRequest> sendRequest(@Nonnull String emailId) {
        return service.sendRequest(emailId);
    }

    @PermitAll
    @Nonnull
    public List<@Nonnull TeamMemberRequest> getAllSentRequestsForCurrentUser() {
        if (GWSecurityUtils.getCurrentAppUser() instanceof Customer) {
            Business findByBusinessAdminId = businessRepo
                    .findByBusinessAdminId(((Customer) GWSecurityUtils.getCurrentAppUser()).getId());
            if (findByBusinessAdminId == null) {
                return new ArrayList<>(0);
            }
            return service.findAllByFromEntity(findByBusinessAdminId);
        }

        return new ArrayList<>(0);
    }

    @PermitAll
    @Nonnull
    public List<@Nonnull TeamMemberRequest> getAllReceivedRequestsForCurrentUser() {
        if (GWSecurityUtils.getCurrentAppUser() instanceof Customer) {
            return service.findAllByToEntity(((Customer) GWSecurityUtils.getCurrentAppUser()));
        }

        return new ArrayList<>(0);
    }

    @PermitAll
    @Nonnull
    public OperationResult<TeamMemberRequest> approveRequest(@Nonnull TeamMemberRequest request) {
        request.setApprovalStatus(ApprovalStatus.APPROVED);
        TeamMemberRequest save = service.save(request);
        return OperationResult.ok(save);
    }
}
