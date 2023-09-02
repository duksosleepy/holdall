import '@vaadin/tabs';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import {AdminCustomerEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, property, state} from 'lit/decorators.js';
// import './admin-customer-ledger-view';
import './admin-customer-orders-view';
import './admin-customer-profile-view';
import {translate} from "lit-translate";

@customElement('admin-customer-details-view')
export class CustomerDetailsView extends AnimationBase {
    @property({
        reflect: true,
    })
    customerId: any;

    @state()
    customer: Customer = {} as Customer;

    @state()
    showProfile: boolean = true;

    @state()
    showOrders: boolean = false;

    @state()
    showLedger: boolean = false;

    render() {
        return html`
            <vaadin-tabs @selected-changed="${this.selectedChanged}">
                <vaadin-tab>${translate('customer.account')}</vaadin-tab>
                <vaadin-tab>${translate('customer.order')}</vaadin-tab>
                <!--                <vaadin-tab>Ledger</vaadin-tab>-->
            </vaadin-tabs>

            <div class="flex gap-l p-l pt-0 flex-1 h-full ${this.showProfile ? '' : 'hidden'}">
                <div class="overflow-auto flex-1 mb-xl p-m">
                    <div class="flex gap-m mb-s">
                        <h3 class="flex-1 pl-xs pt-s">${translate('customer.account-details')}</h3>
                        <div class="${this.customer.userAccount ? '' : 'hidden'}">
                            <vaadin-button theme="" id="change-password-button">Change Password</vaadin-button>
                            <vaadin-button theme="${this.customer.userAccount?.accountNonExpired ? 'error' : ''}"
                                           id="change-activation-button"
                            >${this.customer.userAccount?.accountNonExpired ? 'Deactivate' : 'Acitvate'}
                            </vaadin-button
                            >
                        </div>
                    </div>
                    ${!this.customer || !this.customer.id || this.customer.id < 0
                            ? ''
                            : html`
                                <admin-customer-profile-view .customer=${this.customer}></admin-customer-profile-view>`}
                </div>
            </div>
            <div class="flex gap-l bg-base flex-1 ${this.showOrders ? '' : 'hidden'}">
                ${!this.customer || !this.customer.id || this.customer.id < 0
                        ? ''
                        : html`
                            <admin-customer-orders-view class="flex-1"
                                                        .customer=${this.customer}></admin-customer-orders-view>`}
            </div>

            <div class="flex gap-l p-s pt-0 flex-1 h-full ${this.showLedger ? '' : 'hidden'}">
                <div class="overflow-auto flex-1 mb-xl p-m">
                    ${!this.customer || !this.customer.id || this.customer.id < 0
                            ? ''
                            : html`
                                <admin-customer-ledger-view class="flex-1"
                                                            .customer=${this.customer}></admin-customer-ledger-view>`}
                </div>
            </div>
        `;
    }

    selectedChanged(e: CustomEvent) {
        this.showProfile = e.detail.value == 0;
        this.showOrders = e.detail.value == 1;
        // this.showLedger = e.detail.value == 2;
    }

    async loadCustomer() {
        if (!this.customerId || isNaN(this.customerId) || +this.customerId < 0) {
            return;
        }

        this.customer = await AdminCustomerEndpoint.get(this.customerId);
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'h-full');
        this.loadCustomer();
    }
}