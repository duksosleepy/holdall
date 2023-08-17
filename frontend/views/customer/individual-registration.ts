import {Binder, field} from '@hilla/form';
import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/combo-box';
import {ComboBox, ComboBoxSelectedItemChangedEvent} from '@vaadin/combo-box';
import '@vaadin/date-picker';
import '@vaadin/dialog';
import '@vaadin/email-field';
import '@vaadin/form-layout';
import {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/horizontal-layout';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/number-field';
import '@vaadin/password-field';
import '@vaadin/radio-group';
import {Router} from '@vaadin/router';
import '@vaadin/text-field';
import '@vaadin/vertical-layout';
import '@vaadin/details';
import {formatISO} from 'date-fns';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import CustomerModel from 'Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerModel';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import {CustomerEndpoint, FAQEndpoint, PostalEndpoint, UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import AppUser from "Frontend/generated/com/xor/groundwork/domain/model/user/AppUser";
import PostalProvince from "Frontend/generated/com/xor/holdall/data/model/postal/PostalProvince";
import PostalDistrict from "Frontend/generated/com/xor/holdall/data/model/postal/PostalDistrict";
import Question from "Frontend/generated/com/xor/holdall/data/model/faq/Question";
import {unsafeHTML} from "lit-html/directives/unsafe-html.js";
import {translate} from "lit-translate";

@customElement('individual-registration')
export class IndividualRegistration extends AnimationBase {
    @state()
    showPrimaryInfo: boolean = true;

    @state()
    showEmailVerification: boolean = false;

    @state()
    showBillingInfo: boolean = false;

    @state()
    enteredEmailId: string = '';

    @state()
    enteredName: string = '';
    enteredOTP: string = '';
    validOtps: string[] = [];

    @state()
    sentOTP: string = '';
    @state()
    private today = '';
    private binder = new Binder<Customer, CustomerModel>(this, CustomerModel);
    private responsiveSteps: FormLayoutResponsiveStep[] = [
        {minWidth: 0, columns: 1},
        {minWidth: '500px', columns: 2},
    ];

    @state()
    selectedProvince: PostalProvince | null | undefined = undefined;

    @state()
    selectedDistrict: PostalDistrict | null | undefined = undefined;

    @state()
    selectedPostalWard: PostalWard | null | undefined = undefined;

    @query("#province-district-combo")
    provinceCombo: any;

    @query("#postal-district-combo")
    districtCombo: any;

    @query("#postal-ward-combo")
    wardCombo: any;

    @state()
    provinceData: PostalProvince[] = [];

    @state()
    districtData: PostalDistrict[] = [];

    @state()
    wardsData: PostalWard[] = [];

    @state()
    faqs: Question[] = [];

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
                let regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.lastName).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                let regex = /[=<>;`'~!@#$%^&*()-+=]/;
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
                return value ? value.length <= 12 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.billingAddress.street).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                let regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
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
            <div class="px-xl" id="featured-categories-container-other">
                <img class="object-fit-cover w-full rounded-l main-banner"
                     src="/images/page-headers/new-account-header.jpg"
                     alt="FAQ's">

                <div class="p-xl flex flex-col justify-center items-center p-0-xs">
                    <div class="flex flex-col py-xl w-700 border-b border-contrast">
                        <h1 class="text-xxxl">${translate("membership.title")}</h1>
                        <div class="${this.showPrimaryInfo ? '' : ' hidden'} flex gap-l">
                            <div class="flex flex-col">
                                <vaadin-form-layout>
                                    <vaadin-text-field
                                            label="${translate("global.first-name")}"
                                            placeholder="e.g John"
                                            required
                                            ${field(this.binder.model.firstName)}
                                            @value-changed=${(evt: CustomEvent) => (this.enteredName = evt.detail.value)}
                                    >
                                    </vaadin-text-field>
                                    <vaadin-text-field
                                            label="${translate("global.last-name")}"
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
                                            label="${translate("global.password")}"
                                            required
                                            ${field(this.binder.model.userAccount.password)}
                                    ></vaadin-password-field>
                                    <vaadin-password-field
                                            label="${translate("global.ret-password")}"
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
                                    <vaadin-button class="w-full" theme="primary large"
                                                   @click=${this.validatePrimaryInfo}>
                                        ${translate("global.next")}
                                        <vaadin-icon icon="vaadin:check-circle-o"></vaadin-icon>
                                    </vaadin-button>
                                </div>
                            </div>
                        </div>

                        <div class="${this.showEmailVerification ? '' : ' hidden'} flex gap-l">
                            <div class="flex flex-col">
                                <h1>Verify Email Address</h1>
                                <p class="font-semibold">
                                    To verify your Email address, a One Time Password(OTP) has been sent to
                                    ${this.enteredEmailId}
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
                                    <vaadin-button class="w-full" theme="primary success large"
                                                   @click=${this.validateOTP}>
                                        Validate
                                        <vaadin-icon icon="vaadin:check-circle-o"></vaadin-icon>
                                    </vaadin-button>
                                </div>
                            </div>
                        </div>

                        <div class="${this.showBillingInfo ? '' : ' hidden'} flex gap-l">
                            <div class="flex flex-col">
                                <h2>Billing Information</h2>
                                <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                                    <vaadin-number-field
                                            colspan="2"
                                            label="Mobile"
                                            ${field(this.binder.model.mobileNo)}
                                            helper-text="Please type your 10 digit mobile no here."
                                    >
                                    </vaadin-number-field>
                                    <vaadin-combo-box
                                            colspan="2"
                                            label="${translate("global.city")}"
                                            id="province-district-combo"
                                            .items="${this.provinceData}"
                                            item-label-path="name"
                                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalProvince>) => {
                                                this.selectedProvince = evt.detail.value;
                                                this.updateDistrictData().then();
                                            }}"
                                    ></vaadin-combo-box>
                                    <vaadin-combo-box
                                            colspan="2"
                                            ?disabled="${!this.selectedProvince}"
                                            id="postal-district-combo"
                                            label="${translate("global.district")}"
                                            .items="${this.districtData}"
                                            item-label-path="name"
                                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalDistrict>) => {
                                                this.selectedDistrict = evt.detail.value;
                                                this.updateWardData().then();
                                            }}"
                                    ></vaadin-combo-box>
                                    <vaadin-combo-box
                                            colspan="2"
                                            ?disabled="${!this.selectedDistrict}"
                                            id="postal-ward-combo"
                                            label="${translate("global.ward")}"
                                            item-label-path="wardName"
                                            .selectedItem=${null}
                                            .items="${this.wardsData}"
                                            ${field(this.binder.model.billingAddress.ward)}
                                            @selected-item-changed="${(evt: ComboBoxSelectedItemChangedEvent<PostalWard>) => {
                                                this.selectedPostalWard = evt.detail.value;
                                            }}"
                                    ></vaadin-combo-box>
                                    <div colspan="2">
                                        ${this.selectedPostalWard ? this.selectedPostalWard.stringValue : ''}
                                    </div>
                                    <vaadin-text-field
                                            colSpan="2"
                                            label="${translate("global.address")}"
                                            ${field(this.binder.model.billingAddress.street)}
                                    ></vaadin-text-field>

                                </vaadin-form-layout>

                                <div class="flex justify-center items-center w-full mt-xl gap-l">
                                    <div class="flex flex-row justify-center items-center w-full mt-xl gap-l">
                                        <vaadin-button class="w-full" theme="primary large"
                                                       @click=${() => this.saveCustomerData()}>
                                            Create Account
                                        </vaadin-button>
                                        <vaadin-button
                                                class="w-full"
                                                theme="error"
                                                @click=${(evt: CustomEvent) => {
                                                    Router.go('/');
                                                }}>Cancel
                                        </vaadin-button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="px-xl">
                <div class="p-xl flex flex-col justify-center items-center">
                    <div class="flex flex-col py-xl w-700">
                        <h1 class="text-xxxl">${translate("membership.contact-info")}</h1>
                        <div class="flex justify-between flex-col-xs gap-m-xs">
                            <div class="flex flex-col gap-xl">
                                <div class="flex flex-col gap-m">
                                    <span class="text-xl font-bold">${translate("membership.phone")}</span>
                                    <span>+84 1335 334 635</span>
                                </div>
                                <div class="flex flex-col gap-m">
                                    <span class="text-xl font-bold">${translate("membership.address")}</span>
                                    <span>268 4395 Benedum Drive, New York, NY, 90025</span>
                                </div>
                            </div>
                            <div class="flex flex-col gap-xl">
                                <div class="flex flex-col gap-m">
                                    <span class="text-xl font-bold">Email</span>
                                    <span>Support@holdall.com</span>
                                </div>
                                <div class="flex flex-col gap-m">
                                    <span class="text-xl font-bold">${translate("membership.working-hours")}</span>
                                    <span>Mon - Sat 8:00 AM - 5:00 PM</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="px-xl bg-grey">
                <div class="p-xl flex flex-col justify-center items-start">
                    <div class="flex-1 flex gap-m m-xl p-xl mb-0 pb-0">
                        <h1 class="font-size-landing">${translate("membership.why-us")}</h1>
                        <span class="text-secondary pt-m text-s">${translate("membership.why-us-sub")}</span>
                    </div>
                    <div class="flex-1 flex gap-m m-xl p-xl mt-0 pt-0 justify-between">
                        <img class="w-240" src="/images/account/why-us-1.png" alt="why-choose-1">
                        <img class="w-240" src="/images/account/why-us-2.png" alt="why-choose-1">
                        <img class="w-240" src="/images/account/why-us-3.png" alt="why-choose-1">
                        <img class="w-240" src="/images/account/why-us-4.png" alt="why-choose-1">
                    </div>
                </div>
            </div>
            <div class="px-xl">
                <div class="p-xl flex flex-col justify-center items-center">
                    ${this.faqs && this.faqs.length > 0
                            ? html`
                                <div class="flex flex-col py-xl w-700">
                                    <h1 class="text-xxxl">${translate("global.faq")}?</h1>
                                    ${this.faqs.map(
                                            (faq) => html`
                                                <vaadin-details theme="reverse custom-faq"
                                                                class="border-b border-contrast-30">
                                                    <div slot="summary"><span
                                                            class="text-body text-xl">${faq.question}</span></div>
                                                    <div class="pt-m pb-m text-l">${unsafeHTML(faq.answer)}</div>
                                                </vaadin-details>`
                                    )}
                                </div>`
                            : html``}
                </div>
            </div>
        `;
    }

    async saveCustomerData() {
        const valid = await this.binder.validate();
        console.warn(valid);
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
                AppNotification.showError('Please correct errors!!');
            }
        } catch (e) {
            AppNotification.showError('Please correct errors!!');
        }
    }

    goToPrimaryInfo() {
        this.nextClicked(true, false, false);
    }

    validateOTP() {
        if (this.validOtps.includes(this.enteredOTP + '')) {
            let combo = document.querySelector('#ward-combo') as HTMLSelectElement;
            if (combo) {
                combo.value = '';
            }
            this.nextClicked(false, false, true);
            return;
        }

        AppNotification.showError('Please enter valid OTP');
    }

    async validatePrimaryInfo() {
        if (!this.enteredEmailId || !this.enteredEmailId.length || this.enteredEmailId.length <= 0) {
            return;
        }

        let isUnique = await UserInfoEndpoint.isUserNameUnique(this.enteredEmailId, undefined);
        if (!isUnique) {
            return;
        }

        if (this.binder.model.firstName.toString().length <= 0) {
            return;
        }

        if (this.binder.model.lastName.toString().length <= 0) {
            return;
        }
        let OTP = await UserInfoEndpoint.sendOTPMail(this.enteredName, this.enteredEmailId);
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

        if (this.showBillingInfo && this.wardCombo) {
            (this.wardCombo as ComboBox).clear();
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('flex', 'flex-col', 'w-full', 'mt-20', 'box-border', 'p-0-xs');
        this.provinceData = await PostalEndpoint.getProvinces();
        this.faqs = await FAQEndpoint.getFaqs();
        this.scrollToTop();
    }

    private clearForm() {
        (document.querySelector('#otp-field') as HTMLInputElement).value = '';
        this.binder.clear();
    }

    private async updateDistrictData() {
        if (!this.selectedProvince) {
            this.districtData = [];
            return;
        }

        this.districtData = await PostalEndpoint.getDistricts(this.selectedProvince.id!);
    }

    private async updateWardData() {
        if (!this.selectedDistrict) {
            this.wardsData = [];
            return;
        }

        this.wardsData = await PostalEndpoint.getWards(this.selectedDistrict.id!);
    }
}