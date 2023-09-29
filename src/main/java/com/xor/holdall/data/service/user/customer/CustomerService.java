package com.xor.holdall.data.service.user.customer;

import com.xor.groundwork.annotations.gwsearch.GWSearchFilterType;
import com.xor.groundwork.commons.utils.CalendarConverter;
import com.xor.groundwork.commons.utils.CommonUtils;
import com.xor.groundwork.commons.utils.PasswordGenerator;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.groundwork.domain.model.user.service.AppUserService;
import com.xor.groundwork.springboot.data.repository.GWFilter;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.config.AppMailSenderHelper;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNote;
import com.xor.holdall.data.model.salesorder.creditnote.CreditNoteRefund;
import com.xor.holdall.data.model.salesorder.payments.CustomerPayment;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentApply;
import com.xor.holdall.data.model.salesorder.payments.CustomerPaymentRefund;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.business.Business;
import com.xor.holdall.data.model.user.customer.ledger.CLETransactionType;
import com.xor.holdall.data.model.user.customer.ledger.CustomerLedger;
import com.xor.holdall.data.model.user.customer.ledger.CustomerLedgerEntry;
import com.xor.holdall.data.model.user.roles.customer.CustomerRole;
import com.xor.holdall.data.repository.customer.BusinessRepository;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.service.salesorder.SalesOrderService;
import com.xor.holdall.data.service.salesorder.creditnote.CreditNoteService;
import com.xor.holdall.data.service.salesorder.customerpayment.CustomerPaymentService;
import com.xor.holdall.utils.EComAppUtils;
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

    private final AppUserService appUserService;


    @Autowired
    public CustomerService(CustomerRepository repo, BusinessRepository businessRepository,
                           PasswordEncoder passwordEncoder, AppMailSenderHelper mailSender, SalesOrderService soService,
                           CustomerPaymentService customerPaymentService, CreditNoteService creditNoteService, AppUserService appUserService) {
        super(repo);
        this._repo = repo;
        this.businessRepository = businessRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
        this.soService = soService;
        this.customerPaymentService = customerPaymentService;
        this.creditNoteService = creditNoteService;
        this.appUserService = appUserService;
        addBeforeSaveNewCallback(this::beforeCreateNew);
        addBeforeSaveNewCallback(this::afterCreateNew);
    }

    public Customer updatePassword(Customer user) {
        if (Objects.nonNull(user.getUserAccount())) {
            user.getUserAccount().setPassword(passwordEncoder.encode(user.getUserAccount().getPassword()));
        }
        return save(user);
    }

    public Customer changeActivationStatus(Customer user, boolean activation) {
        if (Objects.nonNull(user.getUserAccount())) {
            user.getUserAccount().setAccountNonExpired(activation);
        }
        return save(user);
    }

    private void afterCreateNew(Customer data) {
        try {
            new Thread(new Runnable() {
                @Override
                public void run() {
//                    mailSender.sendWelcomEmail(data);
                }
            }).start();
        } catch (Exception e) {
        }

    }

    private void beforeCreateNew(Customer data) {
        AppUser userAcc = data.getUserAccount();
        if (Objects.isNull(userAcc)) {
            userAcc = new AppUser();
            userAcc.setPassword(PasswordGenerator.PasswordGeneratorBuilder.getBuilder().useDigits(true).useUpper(true).useLower(true).usePunctuation(true).build().generate(8));
        }

        data.setUserAccount(userAcc);
        var user = EComAppUtils.setupAppUserFromCustomer(data);
        user = appUserService.save(user);

        data.setUserAccount(user);

        if (data.getParentBusiness() != null && data.getParentBusiness().getDateOfIncorporation() == null) {
            data.getParentBusiness().setDateOfIncorporation(LocalDate.now());
        }

        if (data.getCreationDate() == null) {
            data.setCreationDate(LocalDateTime.now());
        }

        if (Objects.nonNull(data.getBillingAddress())) {
            if (StringUtils.isBlank(data.getBillingAddress().getCustomerName())) {
                data.getBillingAddress().setCustomerName(data.getName());
            }
            data.getBillingAddress().setAddressPhoneNo(data.getMobileNo());

            if (CollectionUtils.isEmpty(data.getShippingAddresses())) {
                Set<PostalAddress> shippingAddresses = new HashSet<>();
                shippingAddresses.add(new PostalAddress(data.getBillingAddress()));
                data.setShippingAddresses(shippingAddresses);
            }
        }
    }

    public Business findByGstNo(String gstNo) {
        return businessRepository.findByGstNo(gstNo);
    }

    @Override
    public Page<Customer> findAnyMatching(Optional<CustomerFilters> filter, Pageable pageable) {

        if (filter.isEmpty()) {
            return _repo.findAll(pageable);
        }

        CustomerFilters customerFilters = filter.get();
        if (StringUtils.isNotBlank(customerFilters.getSearchTerm())) {
            return _repo.findDistinctByFilters(customerFilters.getSearchTerm(), pageable);
        }

        return _repo.findAll(pageable);
    }

    @Override
    public List<Customer> findAnyMatching(Optional<CustomerFilters> filter) {
        if (filter.isEmpty()) {
            return CommonUtils.iterableToList(_repo.findAll());
        }

        CustomerFilters customerFilters = filter.get();
        if (StringUtils.isNotBlank(customerFilters.getSearchTerm())) {
            return _repo.findDistinctByFilters(customerFilters.getSearchTerm());
        }

        return CommonUtils.iterableToList(_repo.findAll());
    }

    @Override
    public long countAnyMatchingByFilter(Optional<CustomerFilters> filter) {
        if (filter.isEmpty()) {
            return _repo.count();
        }

        CustomerFilters customerFilters = filter.get();
        if (StringUtils.isNotBlank(customerFilters.getSearchTerm())) {
            return _repo.countDistinctByUsername(customerFilters.getSearchTerm());
        }

        return _repo.count();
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
            entry.setDate(Objects.nonNull(customerPayment.getPaymentReceivedAt()) ? customerPayment.getPaymentReceivedAt() : customerPayment.getCreationDate());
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
                    entry.setDate(CalendarConverter.localDateToLocalDateTime(order.getOrderDate()));
                    entry.setPayment(0d);
                    entry.setAmount(CommonUtils.mathRound(order.getTotalAmount()));
                    entry.setTransactionType(CLETransactionType.INVOICE);
                    entry.setInvoiceNo(
                            StringUtils.isNotBlank(order.getOrderNo()) ? order.getOrderNo() : "");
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

            String description = "Credit note of " + CommonUtils.formatToCurrency(entry.getPayment())
                    + " created, <br/>Order No: "
                    + creditNote.getForReturn().getForOrder().getOrderNo() + "<br/>Exchange Order No: "
                    + creditNote.getForReturn().getPlacedOrder().getOrderNo();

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
                    refundEntry.setInvoiceNo(refund.getOnOrder().getOrderNo());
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

    public Customer findByMobileNo(String mobileNo) {
        return _repo.findByMobileNo(mobileNo);
    }

    public Customer findByUsername(String emailId) {
        return _repo.findByEmail(emailId);
    }

    public Customer findByUserAccountId(Long userAccountId) {
        return _repo.findByUserAccountId(userAccountId);
    }
}