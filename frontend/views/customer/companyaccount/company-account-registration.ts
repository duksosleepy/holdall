import {Binder, field} from '@hilla/form';
import '@vaadin/button';
import '@vaadin/combo-box';
import {ComboBoxRenderer} from '@vaadin/combo-box';
import '@vaadin/date-picker';
import '@vaadin/dialog';
import '@vaadin/email-field';
import {showErrorNotification, showNotification} from '@vaadin/flow-frontend/a-notification';
import '@vaadin/form-layout';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/number-field';
import '@vaadin/password-field';
import '@vaadin/radio-group';
import {Router} from '@vaadin/router';
import '@vaadin/text-field';
import '@vaadin/vertical-layout';
import PostalState from 'Frontend/generated/com/xor/holdall/data/model/postal/PostalState';
import CompanyAccountBusiness
  from 'Frontend/generated/com/xor/holdall/data/model/user/customer/business/CompanyAccountBusiness';
import CompanyAccount from 'Frontend/generated/com/xor/holdall/data/model/user/customer/company/CompanyAccount';
import CompanyAccountModel
  from 'Frontend/generated/com/xor/holdall/data/model/user/customer/company/CompanyAccountModel';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import {
  CompanyAccountBusinessEndpoint,
  CompanyAccountEndpoint,
  PostalEndpoint,
  UserInfoEndpoint,
} from 'Frontend/generated/endpoints';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {AnimationBase} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, property, state} from 'lit/decorators.js';

@customElement('company-account-registration')
export class CompanyAccountRegistration extends AnimationBase {
    @property({
        reflect: true,
    })
    toEditId: any = '';

    @state()
    showPanField: boolean = false;

    @state()
    showGSTField: boolean = false;

    @state()
    enteredEmailId: string = '';

    @state()
    businessData: CompanyAccountBusiness[] = [];

    postalStates: PostalState[] = [];

    private binder = new Binder<CompanyAccount, CompanyAccountModel>(this, CompanyAccountModel);

    private companyAccountToEdit: CompanyAccount = {} as CompanyAccount;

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
        this.binder.for(this.binder.model.password).addValidator({
            message: 'Please enter valid password',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.mobileNo).addValidator({
            message: 'Please enter valid contact no.',
            validate: async (value: string) => {
                var regex = /^\d+$/;
                const reg = new RegExp(regex);
                return value ? reg.test(value) : false;
            },
        });

        this.binder.for(this.binder.model.mobileNo).addValidator({
            message: 'Oops, we already have account with this contact no!!',
            validate: async (contactNo: string) => {
                return await UserInfoEndpoint.isContactNoUnique(contactNo, this.binder.value.id!);
            },
        });

        this.binder.for(this.binder.model.username).addValidator({
            message: 'Oops, this email id is already registred!!',
            validate: async (emailId: string) => {
                return await UserInfoEndpoint.isUserNameUnique(emailId, this.binder.value.id!);
            },
        });
    }

    render() {
        return html`
            <div class="backend-page p-l flex gap-l container overflow-scroll">
                <div class="page-body flex flex-col" style="height: 100%;">
                    <vaadin-form-layout>
                        <vaadin-text-field
                                label="First Name"
                                placeholder="e.g John"
                                required
                                ${field(this.binder.model.firstName)}
                        ></vaadin-text-field>
                        <vaadin-text-field
                                label="Last Name"
                                placeholder="e.g Smith"
                                required
                                ${field(this.binder.model.lastName)}
                        ></vaadin-text-field>
                        <vaadin-email-field
                                label="Email"
                                placeholder="e.g abc@gmail.com"
                                required
                                ${field(this.binder.model.username)}
                                @value-changed=${(evt: CustomEvent) => (this.enteredEmailId = evt.detail.value)}
                        >
                        </vaadin-email-field>
                        ${!this.companyAccountToEdit || !this.companyAccountToEdit.id || this.companyAccountToEdit.id <= 0
                                ? html`
                                    <vaadin-password-field
                                            label="Password"
                                            required
                                            ${field(this.binder.model.password)}
                                    ></vaadin-password-field>`
                                : html``}
                        <vaadin-text-field label="Designation" required
                                           ${field(this.binder.model.designation)}></vaadin-text-field>
                        <vaadin-number-field label="Mobile" ${field(this.binder.model.mobileNo)}>
                            <div slot="prefix">+84</div>
                        </vaadin-number-field>
                        <vaadin-combo-box
                                label="Company"
                                item-label-path="businessName"
                                item-value-path="id"
                                .items="${this.businessData}"
                                ${field(this.binder.model.parentBusiness)}
                        ></vaadin-combo-box>
                    </vaadin-form-layout>
                    <div class="flex justify-center items-center w-full mt-xl gap-l">
                        <vaadin-button theme="primary success large" @click=${this.save}> Save</vaadin-button>
                        <vaadin-button theme="error large" @click=${() => Router.go('/secured/company-account-view')}>
                            Cancel
                        </vaadin-button>
                    </div>
                </div>
            </div>`;
    }

    async save() {
        const valid = await this.binder.validate();
        if (valid.length > 1) {
            showErrorNotification('Please correct errors');
            return;
        }

        try {
            const companyAccount = this.binder.value;
            companyAccount.approvalStatus = ApprovalStatus.APPROVED;
            const saved = await CompanyAccountEndpoint.registerAsBusiness(companyAccount);
            if (saved.result) {
                this.clearForm();
                showNotification('Account Created', {
                    position: 'middle',
                    theme: 'success',
                    duration: 4000,
                });
                Router.go('/secured/company-account-view');
            } else {
                showErrorNotification('Please correct errors!!');
            }
        } catch (e) {
            showErrorNotification('Please correct errors!!');
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('flex', 'flex-col', 'w-full', 'mt-20', 'p-l', 'box-border');
        this.postalStates = await PostalEndpoint.getStates();
        this.businessData = await CompanyAccountBusinessEndpoint.list('');
        this.loadEdit();
    }

    async loadEdit() {
        if (this.toEditId && this.toEditId > 0) {
            this.companyAccountToEdit = await CompanyAccountEndpoint.get(this.toEditId);
            if (this.companyAccountToEdit) {
                this.binder.read(this.companyAccountToEdit);
            }
        }
    }

    private rendererPostal: ComboBoxRenderer<PostalState> = (root, _, {item: state}) => {
        render(html`
            <div style="display: flex;">${CommonUIUtils.upperCaseUnderscoreToHumanFriendly(state)}</div>`, root);
    };

    private clearForm() {
        this.binder.clear();
    }
}