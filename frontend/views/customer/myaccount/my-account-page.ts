import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/dialog';
import '@vaadin/email-field';
import '@vaadin/grid';
import '@vaadin/icon';
import '@vaadin/icons';
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import '@vaadin/scroller';
import '@vaadin/text-field';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import '@vaadin/vertical-layout';
import Business from 'Frontend/generated/com/xor/holdall/data/model/user/customer/business/Business';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import {UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import './my-orders';
import './user-profile';
import {isLoggedIn} from "Frontend/login/auth";

@customElement('my-account-view')
export class MyAccount extends View implements BeforeEnterObserver {
    @state()
    showProfile: boolean = true;

    @state()
    showOrders: boolean = false;

    currentCustomerInfo: Customer = {} as Customer;

    @state()
    currentUserBusiness: Business | undefined = undefined;

    @query('#member-email-field')
    memberEmailField: any;

    sendingChildRequest: boolean = false;
    sendMemberEmail: string = '';

    @state()
    childAccountError: string = '';

    render() {
        if (!this.currentCustomerInfo || !this.currentCustomerInfo.id || this.currentCustomerInfo.id < 0) {
            return html``;
        }

        return html`
            <div class="container flex flex-col" style="min-height: 70vh">
                <div class="flex flex-row flex-1 mt-xl mb-xl gap-xl profile-container">
                    <div class="side-menu">
                        <ul class="list-none font-semibold text-l">

                            <li
                                    class="cursor-pointer border-b mb-m pt-m ${this.showOrders ? 'text-primary' : ''}"
                                    @click=${() => {
                                        this.showProfile = false;
                                        this.showOrders = true;
                                    }}
                            >
                                Orders
                            </li>
                            <li
                                    class="cursor-pointer border-b mb-m pt-m ${this.showProfile ? 'text-primary' : ''}"
                                    @click=${() => {
                                        this.showProfile = true;
                                        this.showOrders = false;
                                    }}
                            >
                                Profile
                            </li>
                        </ul>
                    </div>
                    <div class="flex flex-col ml-l flex-1 info-container">
                        <div class="p-l ${this.showProfile ? '' : 'hidden'}">
                            <profile-view></profile-view>
                        </div>
                        <div class="p-l ${this.showOrders ? '' : 'hidden'}">
                            <my-orders-view></my-orders-view>
                        </div>
                    </div>
                </div>
            </div>
        `;
    }

    async refreshCustomerData() {
        this.currentCustomerInfo = await UserInfoEndpoint.getCurrentCustomerInfo();
        this.currentUserBusiness = await UserInfoEndpoint.getCurrentBusinessInfo();
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        if (!isLoggedIn()) {
            return _commands.redirect('/login-register');
        }

        await this.refreshCustomerData();
        return;
    }
}
