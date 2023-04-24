import {Binder, field} from '@hilla/form';
import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/combo-box';
import {ComboBoxDataProvider, ComboBoxSelectedItemChangedEvent} from '@vaadin/combo-box';
import type {ComboBoxLitRenderer} from '@vaadin/combo-box/lit.js';
import {comboBoxRenderer} from '@vaadin/combo-box/lit.js';
import '@vaadin/date-picker';
import '@vaadin/dialog';
import '@vaadin/email-field';
import {showErrorNotification} from '@vaadin/flow-frontend/a-notification';
import '@vaadin/form-layout';
import {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/horizontal-layout';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/number-field';
import '@vaadin/password-field';
import '@vaadin/radio-group';
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import '@vaadin/text-field';
import '@vaadin/vertical-layout';
import {formatISO} from 'date-fns';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import CustomerModel from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerModel';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import {CustomerEndpoint, PostalEndpoint, UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {AnimationBase} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import AppUser from "Frontend/generated/com/xor/groundwork/domain/model/user/AppUser";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import {
    ComboBoxDataProviderCallback,
    ComboBoxDataProviderParams
} from "@vaadin/combo-box/src/vaadin-combo-box-data-provider-mixin";

@customElement('individual-registration')
export class IndividualRegistration extends AnimationBase implements BeforeEnterObserver {
    @state()
    showPrimaryInfo: boolean = true;

    @state()
    showEmailVerification: boolean = false;

    @state()
    showBillingInfo: boolean = false;

    @state()
    showEmailUsedDialog: boolean = false;

    @state()
    enteredEmailId: string = '';

    @state()
    enteredName: string = '';
    enteredOTP: string = '';
    validOtps: string[] = [];

    @state()
    sentOTP: string = '';
    @state()
    selectedPostalWard: PostalWard | null | undefined = undefined;
    @state()
    private today = '';
    private binder = new Binder<Customer, CustomerModel>(this, CustomerModel);
    private responsiveSteps: FormLayoutResponsiveStep[] = [
        {minWidth: 0, columns: 1},
        {minWidth: '500px', columns: 2},
    ];

    constructor() {
        super();
        this.setupBinder();
    }

    setupBinder() {
        this.binder.for(this.binder.model.firstName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.lastName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.firstName).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.lastName).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.userAccount.password).addValidator({
            message: 'Please enter valid password',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });
        this.binder.for(this.binder.model.userAccount.repeatPassword).addValidator({
            message: 'Please enter valid password',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.mobileNo).addValidator({
            message: 'Please enter valid contact no (max 10 digits)',
            validate: async (value: string) => {
                var regex = /^\d+$/;
                const reg = new RegExp(regex);
                return value ? reg.test(value) && value.length == 10 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.billingAddress.addressLine1).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.billingAddress.addressLine2).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: false,
        });

        this.binder.for(this.binder.model.billingAddress.landmark).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: false,
        });

        this.binder.addValidator({
            message: 'Please enter valid mobile no',
            validate: (value: Customer) => {
                let pattern = /^[6789]\d{9}$/;
                if (!value.mobileNo.match(pattern)) {
                    return [{property: this.binder.model.mobileNo}];
                }
                return [];
            },
            impliesRequired: true,
        });

        this.binder.addValidator({
            message: 'Passwords do not match',
            validate: (value: Customer) => {
                if (value.userAccount?.password != value.userAccount?.repeatPassword) {
                    return [{property: this.binder.model.userAccount.repeatPassword}];
                }
                return [];
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.mobileNo).addValidator({
            message: 'Oops, we already have account with this contact no!!',
            validate: async (contactNo: string) => {
                return await UserInfoEndpoint.isContactNoUnique(contactNo, this.binder.value.id!);
            },
        });

        this.binder.for(this.binder.model.email).addValidator({
            message: 'Oops, this email id is already registered!!',
            validate: async (emailId: string) => {
                return await UserInfoEndpoint.isUserNameUnique(emailId, this.binder.value.id!);
            },
        });
    }

    firstUpdated() {
        this.today = formatISO(Date.now(), {representation: 'date'});
    }

    render() {
        return html`
            <div
                    class="${this.showPrimaryInfo ? '' : ' hidden'} p-l flex gap-l"
                    style="height: 520px; margin: auto;"
            >
                <div class="flex flex-col">
                    <h2 class="text-center mt-m">New Account</h2>
                    <vaadin-form-layout>
                        <vaadin-text-field
                                colspan="2"
                                label="First Name"
                                placeholder="e.g John"
                                required
                                ${field(this.binder.model.firstName)}
                                @value-changed=${(evt: CustomEvent) => (this.enteredName = evt.detail.value)}
                        >
                        </vaadin-text-field>
                        <vaadin-text-field
                                colspan="2"
                                label="Last Name"
                                placeholder="e.g Smith"
                                required
                                ${field(this.binder.model.lastName)}
                        >
                        </vaadin-text-field>
                        <vaadin-email-field
                                colspan="2"
                                label="Email"
                                placeholder="e.g abc@gmail.com"
                                required
                                ${field(this.binder.model.email)}
                                @value-changed=${(evt: CustomEvent) => (this.enteredEmailId = evt.detail.value)}
                        >
                        </vaadin-email-field>
                        <vaadin-password-field
                                colspan="2"
                                label="Password"
                                required
                                ${field(this.binder.model.userAccount.password)}
                        ></vaadin-password-field>
                        <vaadin-password-field
                                colspan="2"
                                label="Retype Password"
                                required
                                ${field(this.binder.model.userAccount.repeatPassword)}
                                @keypress=${(evt: KeyboardEvent) => {
                                    if (evt.code === 'Enter' || evt.code === 'NumpadEnter') {
                                        this.validatePrimaryInfo();
                                    }
                                }}
                        ></vaadin-password-field>
                    </vaadin-form-layout>
                    <div class="flex justify-center items-center w-full mt-xl">
                        <vaadin-button class="w-full" theme="primary large" @click=${this.validatePrimaryInfo}>
                            Next
                            <vaadin-icon icon="vaadin:check-circle-o"></vaadin-icon>
                        </vaadin-button>
                    </div>
                </div>
            </div>

            <div
                    class="${this.showEmailVerification ? '' : ' hidden'} p-l flex gap-l"
                    style="height: 520px; margin: auto; max-width:700px;"
            >
                <div class="flex flex-col">
                    <h2>Verify Email Address</h2>
                    <p class="font-semibold">
                        To verify your Email address, a One Time Password(OTP) has been sent to ${this.enteredEmailId}
                    </p>
                    <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                        <vaadin-number-field
                                id="otp-field"
                                colspan="2"
                                label="Enter OTP"
                                .max=${9999}
                                @value-changed=${(evt: CustomEvent) => (this.enteredOTP = evt.detail.value)}
                                @keypress=${(evt: KeyboardEvent) => {
                                    if (evt.code === 'Enter' || evt.code === 'NumpadEnter') {
                                        this.validateOTP();
                                    }
                                }}
                        >
                        </vaadin-number-field>
                        <div>${this.validOtps ? this.validOtps : ""}</div>
                    </vaadin-form-layout>
                    <div class="flex flex-row justify-center items-center w-full mt-xl gap-l">
                        <vaadin-button class="w-full" theme="primary large" @click=${this.goToPrimaryInfo}>
                            Change Email Id
                            <vaadin-icon icon="vaadin:check-circle-o"></vaadin-icon>
                        </vaadin-button>
                        <vaadin-button class="w-full" theme="primary success large" @click=${this.validateOTP}>
                            Validate
                            <vaadin-icon icon="vaadin:check-circle-o"></vaadin-icon>
                        </vaadin-button>
                    </div>
                </div>
            </div>

            <div
                    class="${this.showBillingInfo ? '' : ' hidden'} p-l flex gap-l"
                    style="height: 100%; margin: auto; max-width:700px;"
            >
                <div class="flex flex-col">
                    <h2>Billing Information</h2>
                    <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                        <vaadin-number-field
                                colspan="2"
                                label="Mobile"
                                max="12"
                                ${field(this.binder.model.mobileNo)}
                                helper-text="Please type your 10 digit mobile no here."
                        >
                            <div slot="prefix">+84</div>
                        </vaadin-number-field>
                        <vaadin-text-field
                                colspan="2"
                                label="Address Line 1"
                                ${field(this.binder.model.billingAddress.addressLine1)}
                        ></vaadin-text-field>
                        <vaadin-text-field
                                colspan="2"
                                label="Address Line 2"
                                ${field(this.binder.model.billingAddress.addressLine2)}
                        ></vaadin-text-field>
                        <vaadin-text-field
                                colspan="2"
                                label="Landmark"
                                ${field(this.binder.model.billingAddress.landmark)}
                        ></vaadin-text-field>
                        <vaadin-combo-box
                                id="ward-combo"
                                colspan="2"
                                label="Ward"
                                item-label-path="wardWithCode"
                                placeholder="Select Ward"
                                .selectedItem=${null}
                                .dataProvider="${this.wardDataProvider}"
                                ${field(this.binder.model.billingAddress.ward)}
                                ${comboBoxRenderer(this.rendererWard, [])}
                                @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalWard>) => {
                                    this.selectedPostalWard = evt.detail.value;
                                }}"
                        ></vaadin-combo-box>
                        <div colspan="2">
                            ${this.selectedPostalWard ? this.selectedPostalWard.stringValue : ''}
                        </div>
                    </vaadin-form-layout>

                    <div class="flex justify-center items-center w-full mt-xl gap-l">
                        <div class="flex flex-row justify-center items-center w-full mt-xl gap-l">
                            <vaadin-button class="w-full" theme="primary large" @click=${() => this.saveCustomerData()}>
                                Create Account
                            </vaadin-button>
                            <vaadin-button
                                    class="w-full"
                                    theme="error"
                                    @click=${(evt: CustomEvent) => {
                                        Router.go('/organization');
                                    }}
                            >Cancel
                            </vaadin-button
                            >
                        </div>
                    </div>
                </div>
            </div>
            <vaadin-dialog
                    aria-label="Create new employee"
                    .opened="${this.showEmailUsedDialog}"
                    .noCloseOnEsc=${true}
                    .noCloseOnOutsideClick=${true}
                    @opened-changed="${(e: CustomEvent) => (this.showEmailUsedDialog = e.detail.value)}"
                    .renderer="${guard([], () => (root: HTMLElement) => {
                        render(
                                html`
                                    <vaadin-vertical-layout theme="spacing" style="align-items: stretch;">
                                        <h2 style="margin: var(--lumo-space-m) 0 0 0; font-size: 1.5em; font-weight: bold;">
                                            Email address alreaady in use
                                        </h2>
                                        <p>
                                            Account already exists with email ${this.enteredEmailId}.<br/>
                                            Sign-in instead to continue with this email address
                                        </p>

                                        <vaadin-vertical-layout style="align-items: stretch;">
                                            <vaadin-button>Sign-in</vaadin-button>
                                            <vaadin-button theme="">Forgot password</vaadin-button>
                                            <vaadin-button theme="primary success"
                                                           @click="${() => (this.showEmailUsedDialog = false)}"
                                            >Continue with different email address
                                            </vaadin-button
                                            >
                                        </vaadin-vertical-layout>
                                    </vaadin-vertical-layout>
                                `,
                                root
                        );
                    })}"
            ></vaadin-dialog> `;
    }

    async saveCustomerData() {
        const valid = await this.binder.validate();
        if (valid.length > 0) {
            AppNotification.showError('Please correct errors', 4000);
            return;
        }

        try {
            const individual = this.binder.value;
            individual.approvalStatus = ApprovalStatus.APPROVED;
            if (!individual.userAccount) {
                individual.userAccount = {} as AppUser;
            }

            individual.userAccount.approvalStatus = ApprovalStatus.APPROVED;
            const saved = await CustomerEndpoint.registerAsCustomer(individual);
            if (saved.result) {
                AppNotification.showSuccess('Thank you for registering with us. User your username and password to login');
                this.clearForm();
                Router.go('/customer-login');
            } else {
                showErrorNotification('Please correct errors!!');
            }
        } catch (e) {
            showErrorNotification('Please correct errors!!');
        }
    }

    goToPrimaryInfo() {
        this.nextClicked(true, false, false);
    }

    validateOTP() {
        if (this.validOtps.includes(this.enteredOTP + '')) {
            var combo = document.querySelector('#ward-combo') as HTMLSelectElement;
            if (combo) {
                combo.value = '';
            }
            this.nextClicked(false, false, true);
            return;
        }

        showErrorNotification('Please enter valid OTP');
    }

    async validatePrimaryInfo() {
        if (!this.enteredEmailId || !this.enteredEmailId.length || this.enteredEmailId.length <= 0) {
            return;
        }

        var isUnique = await UserInfoEndpoint.isUserNameUnique(this.enteredEmailId, undefined);
        if (!isUnique) {
            this.showEmailUsedDialog = true;
            return;
        }

        if (this.binder.model.firstName.toString().length <= 0) {
            return;
        }

        if (this.binder.model.lastName.toString().length <= 0) {
            return;
        }
        var OTP = await UserInfoEndpoint.sendOTPMail(this.enteredName, this.enteredEmailId);
        this.sentOTP = OTP;
        this.validOtps.push(OTP);
        this.nextClicked(false, true, false);
    }

    nextClicked(
        showPrimaryInfo: boolean,
        showEmailVerification: boolean,
        showBillingInfo: boolean
    ) {
        this.showPrimaryInfo = showPrimaryInfo;
        this.showEmailVerification = showEmailVerification;
        this.showBillingInfo = showBillingInfo;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('flex', 'flex-col', 'w-full', 'mt-20', 'p-l', 'box-border');
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
    }

    wardDataProvider: ComboBoxDataProvider<PostalWard> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<PostalWard>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await PostalEndpoint.getPostalWardsPaged(params.filter, page);
        let itemCount = await PostalEndpoint.countPostalWards(params.filter);
        callback(gridData, itemCount);
    };

    private clearForm() {
        (document.querySelector('#otp-field') as HTMLInputElement).value = '';
        this.binder.clear();
    }

    private rendererWard: ComboBoxLitRenderer<PostalWard> = (ward) => html`
        <div style="display: flex;">${ward.wardName + " - " + ward.wardCode}</div>`;
}