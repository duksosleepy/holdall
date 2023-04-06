package com.xor.holdall.data.service.user.customer;

import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.commons.utils.CalendarConverter;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.config.AppMailSenderHelper;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNote;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.CustomerShippingAddress;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.model.user.customer.ledger.CLETransactionType;
import com.xor.holdall.data.model.user.customer.ledger.CustomerLedger;
import com.xor.holdall.data.model.user.customer.ledger.CustomerLedgerEntry;
import com.xor.holdall.data.model.user.roles.SystemUserDefaultRoles;
import com.xor.holdall.data.model.user.roles.customer.CustomerRole;
import com.xor.holdall.data.repository.customer.BusinessRepository;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.restapiconnection.RestConnectionRepository;
import com.xor.holdall.data.restendpoint.RestEndpointConstants;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.data.service.salesorder.creditnote.CreditNoteService;
import com.xor.holdall.data.service.salesorder.customerpayment.CustomerPaymentService;
import com.xor.holdall.data.service.user.gstapiresponse.GSTAPIResponse;
import com.xor.holdall.data.service.user.gstapiresponse.GSTAPITaxpayerInfo;
import com.xor.holdall.restdataoperations.RestDataOperationsHelper;
import com.xor.holdall.utils.AppConstants;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.*;

@Service
public class CustomerService extends AbstractEntityFilterableCrudService<Customer, CustomerFilters> {
    private final transient BusinessRepository businessRepository;
    private final transient PasswordEncoder passwordEncoder;
    private final transient CustomerRepository _repo;
    private final transient AppMailSenderHelper mailSender;

    private final SalesOrderService soService;
    private final CustomerPaymentService customerPaymentService;
    private final CreditNoteService creditNoteService;
    private final RestConnectionRepository restConnectionRepository;

    @Autowired
    public CustomerService(CustomerRepository repo, BusinessRepository businessRepository,
                           PasswordEncoder passwordEncoder, AppMailSenderHelper mailSender, SalesOrderService soService,
                           CustomerPaymentService customerPaymentService, CreditNoteService creditNoteService,
                           RestConnectionRepository restConnectionRepository) {
        super(repo);
        this._repo = repo;
        this.businessRepository = businessRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        addBeforeSaveNewCallback(this::beforeCreateNew);
        addBeforeSaveNewCallback(this::afterCreateNew);
        this.soService = soService;
        this.customerPaymentService = customerPaymentService;
        this.creditNoteService = creditNoteService;
        this.restConnectionRepository = restConnectionRepository;
    }

    public Customer updatePassword(Customer user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return save(user);
    }

    public Customer changeActivationStatus(Customer user, boolean activation) {
        user.setAccountNonExpired(activation);
        return save(user);
    }

    private void afterCreateNew(Customer data) {
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    mailSender.sendWelcomEmail(data);
                }
            }).start();
        } catch (Exception e) {
        }

    }

    private void beforeCreateNew(Customer data) {
        data.setPassword(passwordEncoder.encode(data.getPassword()));
        data.setAccountNonExpired(true);
        data.setCredentialsNonExpired(true);

        if (data.getParentBusiness() != null && data.getParentBusiness().getDateOfIncorporation() == null) {
            data.getParentBusiness().setDateOfIncorporation(LocalDate.now());
        }

        if (data.getCreationDate() == null) {
            data.setCreationDate(LocalDateTime.now());
        }

        if (StringUtils.isBlank(data.getBillingAddress().getAddressAttention())) {
            data.getBillingAddress().setAddressAttention(data.getName());
        }
        data.getBillingAddress().setAddressPhoneNo(data.getMobileNo());

        if (CollectionUtils.isEmpty(data.getShippingAddresses())) {
            Set<CustomerShippingAddress> shippingAddresses = new HashSet<>();
            shippingAddresses.add(new CustomerShippingAddress(data.getBillingAddress()));
            data.setShippingAddresses(shippingAddresses);
        }

        Set<AppUserRole<?>> roles = new HashSet<>();
        roles.add(new CustomerRole());

        data.setRole(roles);
    }

    public Business findByGstNo(String gstNo) {
        return businessRepository.findByGstNo(gstNo);
    }

    public Business createBusiness(@Nonnull String gstNo) {
        try {

            String gstApiEndpoint = AppConstants.GST_API_ENDPOINT + gstNo;
            GSTAPIResponse response = RestDataOperationsHelper.createDefault().getData(gstApiEndpoint,
                    GSTAPIResponse.class);

            if (!response.getError()) {
                GSTAPITaxpayerInfo taxpayerInfo = response.getTaxpayerInfo();
                Business convertToBusiness = taxpayerInfo.convertToBusiness();
                if (StringUtils.equalsAnyIgnoreCase(convertToBusiness.getStauts(), "active")) {
                    Business save = businessRepository.save(convertToBusiness);
                    return save;
                } else {
                    return convertToBusiness;
                }
            } else {
                return null;
            }

        } catch (Exception e) {
            logWarning("Failed to save business");
        }

        return null;
    }

    @Override
    public Page<Customer> findAnyMatching(Optional<CustomerFilters> filter, Pageable pageable) {
        List<String> defaultRoles = Arrays.asList(SystemUserDefaultRoles.STR_ROLE_CUSTOMER);

        if (filter == null || !filter.isPresent()) {
            return _repo.findDistinctByRoleRoleIn(defaultRoles, pageable);
        }

        CustomerFilters customerFilters = filter.get();
        if (CollectionUtils.isEmpty(customerFilters.getRoles())) {
            customerFilters.setRoles(
                    Arrays.asList(SystemUserDefaultRoles.STR_ROLE_CUSTOMER));
        }

        if (StringUtils.isNotBlank(customerFilters.getSearchTerm())) {
            return _repo.findDistinctByFilters(customerFilters.getSearchTerm(),
                    customerFilters.getRoles(), pageable);
        }

        return _repo.findDistinctByRoleRoleIn(customerFilters.getRoles(), pageable);
    }

    @Override
    public List<Customer> findAnyMatching(Optional<CustomerFilters> filter) {
        List<String> defaultRoles = Arrays.asList(SystemUserDefaultRoles.STR_ROLE_CUSTOMER);

        if (filter == null || !filter.isPresent()) {
            return _repo.findDistinctByRoleRoleIn(defaultRoles);
        }

        CustomerFilters customerFilters = filter.get();
        if (CollectionUtils.isEmpty(customerFilters.getRoles())) {
            customerFilters.setRoles(
                    Arrays.asList(SystemUserDefaultRoles.STR_ROLE_CUSTOMER));
        }

        if (StringUtils.isNotBlank(customerFilters.getSearchTerm())) {
            return _repo.findDistinctByFilters(customerFilters.getSearchTerm(),
                    customerFilters.getRoles());
        }

        return _repo.findDistinctByRoleRoleIn(customerFilters.getRoles());
    }

    @Override
    public long countAnyMatchingByFilter(Optional<CustomerFilters> filter) {
        List<String> defaultRoles = Arrays.asList(SystemUserDefaultRoles.STR_ROLE_CUSTOMER);
        if (filter == null || !filter.isPresent()) {
            return _repo.countDistinctByRoleRoleIn(defaultRoles);
        }

        CustomerFilters customerFilters = filter.get();
        if (CollectionUtils.isEmpty(customerFilters.getRoles())) {
            customerFilters.setRoles(defaultRoles);
        }

        if (StringUtils.isNotBlank(customerFilters.getSearchTerm())) {
            return _repo.countDistinctByUsernameNameAndRoles(customerFilters.getSearchTerm(),
                    customerFilters.getRoles());
        }

        return _repo.countDistinctByRoleRoleIn(customerFilters.getRoles());
    }

    public CustomerLedger getCustomerLedger(Long customerId, LocalDate startDate, LocalDate endDate) {
        Double totalOpeningPayment = 0d;
        Double totalOpeningAmount = 0d;
        LocalDateTime startDateTime = Objects.nonNull(startDate) ? startDate.atStartOfDay()
                : LocalDate.of(1990, Month.JANUARY, 1).atStartOfDay();
        LocalDateTime endDateTime = Objects.nonNull(endDate) ? endDate.atTime(23, 59, 59, 59) : LocalDateTime.now();

        CustomerLedger ledger = new CustomerLedger();
        List<CustomerLedgerEntry> entries = new ArrayList<>();
        List<CustomerPayment> payments = customerPaymentService
                .findAnyMatching(GWFilter.build(customerId, GWSearchFilterType.EQUALS, "customer.id"));

        for (CustomerPayment customerPayment : payments) {
            CustomerLedgerEntry entry = new CustomerLedgerEntry();
            entry.setDate(Objects.nonNull(customerPayment.getPaymentReceviedAt()) ? customerPayment.getPaymentReceviedAt() : customerPayment.getCreationDate());
            entry.setPayment(CommonUtils.mathRound(customerPayment.getAmount()));
            entry.setAmount(0d);
            entry.setTransactionType(CLETransactionType.PAYMENT_RECEIVED);
            entry.setPaymentId(customerPayment.getPaymentId());
            entry.setBalance(0d);

            Set<CustomerPaymentApply> appliedOn = customerPayment.getAppliedOn();
            if (CollectionUtils.isNotEmpty(appliedOn)) {
                String description = appliedOn.size() > 1 ? "Applied on Order's: " : "Applied on Order: ";
                var itr = appliedOn.iterator();
                while (itr.hasNext()) {
                    var applied = itr.next();
                    description += applied.getOnOrder().getOrderNo();
                    if (itr.hasNext()) {
                        description += ", ";
                    }
                }

                entry.setDescription(description);
            }

            if (entry.getDate().isBefore(startDateTime)) {
                totalOpeningPayment += entry.getPayment();
            } else if (!entry.getDate().isAfter(endDateTime)) {
                entries.add(entry);
            }

            Set<CustomerPaymentRefund> refunds = customerPayment.getRefunds();
            if (CollectionUtils.isNotEmpty(refunds)) {
                for (CustomerPaymentRefund refund : refunds) {
                    CustomerLedgerEntry refundEntry = new CustomerLedgerEntry();
                    refundEntry.setDate(refund.getCreationDate());
                    refundEntry.setPayment(0d);
                    refundEntry.setAmount(CommonUtils.mathRound(refund.getRefundAmount()));
                    refundEntry.setTransactionType(CLETransactionType.PAYMENT_REFUND);
                    refundEntry.setInvoiceNo(refund.getOnOrder().getOrderNo());
                    refundEntry.setPaymentId(refund.getPayment().getPaymentId());
                    refundEntry.setBalance(0d);
                    if (refundEntry.getDate().isBefore(startDateTime)) {
                        totalOpeningAmount += refundEntry.getAmount();
                    } else if (!refundEntry.getDate().isAfter(endDateTime)) {
                        entries.add(refundEntry);
                    }
                }
            }
        }

        List<SalesOrder> orders = soService
                .findAnyMatching(GWFilter.build(customerId, GWSearchFilterType.EQUALS, "customer.id"));

        if (CollectionUtils.isNotEmpty(orders)) {
            for (SalesOrder order : orders) {
                if (Objects.equals(order.getOrderStatus(), SalesOrderStatus.PROCESSING)
                        || Objects.equals(order.getOrderStatus(), SalesOrderStatus.READY_FOR_DISPATCH)
                        || Objects.equals(order.getOrderStatus(), SalesOrderStatus.SHIPPED)
                        || Objects.equals(order.getOrderStatus(), SalesOrderStatus.DELIVERED)) {
                    CustomerLedgerEntry entry = new CustomerLedgerEntry();
                    entry.setDate(CalendarConverter.localDateToLocalDateTime(order.getInvoiceDate()));
                    entry.setPayment(0d);
                    entry.setAmount(CommonUtils.mathRound(order.getTotalAmount()));
                    entry.setTransactionType(CLETransactionType.INVOICE);
                    entry.setInvoiceNo(
                            StringUtils.isNotBlank(order.getInvoiceNumber()) ? order.getInvoiceNumber() : "");
                    entry.setOrderNo(order.getOrderNo());
                    entry.setBalance(0d);
                    if (entry.getDate().isBefore(startDateTime)) {
                        totalOpeningAmount += entry.getAmount();
                    } else if (!entry.getDate().isAfter(endDateTime)) {
                        entries.add(entry);
                    }
                }
            }
        }

        List<CreditNote> creditNotes = creditNoteService
                .findAnyMatching(GWFilter.build(customerId, GWSearchFilterType.EQUALS, "cutsomer.id"));

        for (CreditNote creditNote : creditNotes) {
            CustomerLedgerEntry entry = new CustomerLedgerEntry();
            entry.setDate(CalendarConverter.localDateToLocalDateTime(creditNote.getOrderDate()));
            entry.setPayment(CommonUtils.mathRound(creditNote.getTotalAmount()));
            entry.setAmount(0d);
            entry.setTransactionType(CLETransactionType.CREDIT_NOTE);
            entry.setBalance(0d);

            String description = "Credit note of " + CommonUtils.formatToINRCurreny(entry.getPayment())
                    + " created, <br/>Order No: "
                    + creditNote.getForReturn().getForOrder().getOrderNo() + "<br/>Exchange Order No: "
                    + creditNote.getForReturn().getPlacedOrder().getOrderNo();

            var conItr = restConnectionRepository.findAll().iterator();
            while (conItr.hasNext()) {
                var connection = conItr.next();
                String conName = connection.getName();
                if (StringUtils.equals(conName, RestEndpointConstants.ZOHO.name())) {
                    if (creditNote.haveDataForConnection(connection,
                            RestEndpointConstants.ZOHO.getCreditNoteNoColName())) {
                        description += "<br/>" + conName + " Credit Note No: " + creditNote.getExternalData(connection,
                                RestEndpointConstants.ZOHO.getCreditNoteNoColName());
                    }
                }
            }

            entry.setDescription(description);
            if (entry.getDate().isBefore(startDateTime)) {
                totalOpeningPayment += entry.getPayment();
            } else if (!entry.getDate().isAfter(endDateTime)) {
                entries.add(entry);
            }

            Set<CreditNoteRefund> refunds = creditNote.getRefunds();
            if (CollectionUtils.isNotEmpty(refunds)) {
                for (CreditNoteRefund refund : refunds) {
                    CustomerLedgerEntry refundEntry = new CustomerLedgerEntry();
                    refundEntry.setDate(CalendarConverter.localDateToLocalDateTime(refund.getDate()));
                    refundEntry.setPayment(0d);
                    refundEntry.setAmount(CommonUtils.mathRound(refund.getRefundAmount()));
                    refundEntry.setTransactionType(CLETransactionType.CREDIT_NOTE_REFUND);
                    refundEntry.setInvoiceNo(refund.getOnOrder().getInvoiceNumber());
                    refundEntry.setPaymentId(refund.getRefundedFrom().getPaymentId());
                    refundEntry.setBalance(0d);
                    if (refundEntry.getDate().isBefore(startDateTime)) {
                        totalOpeningAmount += entry.getAmount();
                    } else if (!refundEntry.getDate().isAfter(endDateTime)) {
                        entries.add(refundEntry);
                    }
                }
            }
        }

        Collections.sort(entries, (o1, o2) -> {
            return o1.getDate().compareTo(o2.getDate());
        });

        Double openingBalance = CommonUtils.mathRound((totalOpeningAmount - totalOpeningPayment));
        Double balance = openingBalance;
        for (CustomerLedgerEntry ledgerEntry : entries) {
            if (Objects.equals(ledgerEntry.getTransactionType(), CLETransactionType.PAYMENT_RECEIVED)
                    || Objects.equals(ledgerEntry.getTransactionType(), CLETransactionType.CREDIT_NOTE)) {
                balance -= ledgerEntry.getPayment();
            } else {
                balance += ledgerEntry.getAmount();
            }

            balance = CommonUtils.mathRound(balance);
            ledgerEntry.setBalance(balance);
        }

        var opening = new CustomerLedgerEntry();
        opening.setBalance(openingBalance);
        opening.setTransactionType(CLETransactionType.OPENING_BALANCE);

        var closing = new CustomerLedgerEntry();
        closing.setBalance(balance);
        closing.setTransactionType(CLETransactionType.CLOSING_BALANCE);

        entries.add(0, opening);
        entries.add(closing);

        ledger.setStartDate(startDate);
        ledger.setEndDate(endDate);
        ledger.setEntries(entries);

        return ledger;
    }
}
