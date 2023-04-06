package com.xor.holdall.data.service.user;

import com.xor.groundwork.domain.model.approval.ApprovalData;
import com.xor.groundwork.domain.model.approval.ApprovalLevel;
import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.result.OperationResult;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.repository.UnsupportedFilterTypeException;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.model.user.customer.business.TeamMemberRequest;
import com.xor.holdall.data.repository.customer.BusinessRepository;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.customer.TeamMemberReqeustRepository;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
public class TeamMemberRequestService extends AbstractEntityFilterableCrudService<TeamMemberRequest, String> {

    private transient final CustomerRepository customerRepository;
    private transient final BusinessRepository businessRepository;
    private transient final TeamMemberReqeustRepository _repo;

    protected TeamMemberRequestService(TeamMemberReqeustRepository repo, CustomerRepository customerRepository,
            BusinessRepository businessRepository) {
        super(repo);
        this._repo = repo;
        this.customerRepository = customerRepository;
        this.businessRepository = businessRepository;

        addBeforeSaveNewCallback(this::beforeSaveNew);
        addAfterSaveCallback(this::afterSave);
    }

    private void beforeSaveNew(TeamMemberRequest request) {
        ApprovalData approvalData = new ApprovalData();
        approvalData.setApprovalStatus(ApprovalStatus.PENDING_FOR_APPROVAL);
        approvalData.setApproverUserId(request.getToEntity().getId());
        approvalData.setLevel(ApprovalLevel.ALPHA_LEVEL);
        approvalData.setDateOfCreation(LocalDateTime.now());

        request.setApprovalStatus(ApprovalStatus.PENDING_FOR_APPROVAL);
        request.setApprovals(Arrays.asList(approvalData));
    }

    private void afterSave(TeamMemberRequest request) {
        if (request.getApprovalStatus().equals(ApprovalStatus.APPROVED)) {
            request.getApprovals().get(0).setApprovalStatus(ApprovalStatus.APPROVED);

            Business business = businessRepository.findById(request.getFromEntity().getId()).orElse(null);
            if (business != null) {
                business.getTeamMembers().add(request.getToEntity());
                businessRepository.save(business);
            }
        }
    }

    public OperationResult<TeamMemberRequest> sendRequest(String emailId) {
        try {
            List<Customer> customers = this.customerRepository.gwFindByFilter(GWFilter.equals(emailId, "username"));
            if (CollectionUtils.isNotEmpty(customers)) {
                Customer customer = customers.get(0);

                if (customer.getParentBusiness() != null) {
                    return OperationResult.error("Account is already associated with other business");
                }

                if (customer.getParentBusiness() != null) {
                    return OperationResult.error(
                            "This account is registered as Business Account you can not add Business account as team member");
                }

                Business currentBusiness = businessRepository
                        .findByBusinessAdminId(SecurityUtils.getCurrentAppUser().getId());
                if (Objects.isNull(currentBusiness)) {
                    return OperationResult.error(
                            "You are not logged in as Business, Please login with business account to add team members");
                }

                TeamMemberRequest teamMemberRequest = new TeamMemberRequest();

                List<TeamMemberRequest> sentRequests = _repo.findAllByFromEntityAndToEntity(currentBusiness, customer);
                boolean alreadyPending = false;

                for (TeamMemberRequest sentRequest : sentRequests) {
                    if (sentRequest.getApprovalStatus().equals(ApprovalStatus.PENDING_FOR_APPROVAL)) {
                        alreadyPending = true;
                    }
                }

                if (alreadyPending) {
                    return OperationResult.error(
                            "You have already sent request to this account, Please wait for them to approve it");
                }

                if (CollectionUtils.isNotEmpty(sentRequests) && sentRequests.size() >= 3) {
                    return OperationResult.error(
                            "You can not send more than 3 requests to same account!");
                }

                teamMemberRequest.setFromEntity(currentBusiness);
                teamMemberRequest.setToEntity(customer);
                var result = this.save(teamMemberRequest);
                return OperationResult.ok(result);
            } else {
                return OperationResult
                        .error("Email ID you entered is not registered in our records, Please check Email Id you have entered!");
            }
        } catch (UnsupportedFilterTypeException e) {
            e.printStackTrace();
        }

        return OperationResult
                .error("Some unexpected error occured, please contact our software administrator for further help.");
    }

    public List<TeamMemberRequest> findAllByFromEntity(Business fromEntity) {
        return _repo.findAllByFromEntity(fromEntity);
    }

    public List<TeamMemberRequest> findAllByToEntity(Customer toEntity) {
        return _repo.findAllByToEntity(toEntity);
    }

}
