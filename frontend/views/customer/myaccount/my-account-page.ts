import '@vaadin/button';
import '@vaadin/checkbox';
import '@vaadin/dialog';
import '@vaadin/email-field';
import '@vaadin/grid';
import type {GridItemModel} from '@vaadin/grid';
import '@vaadin/icon';
import '@vaadin/icons';
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import '@vaadin/scroller';
import '@vaadin/text-field';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import '@vaadin/vertical-layout';
import {showNotification} from 'Frontend/../target/flow-frontend/a-notification';
import Business from 'Frontend/generated/com/xor/holdall/data/model/user/customer/business/Business';
import TeamMemberRequest from 'Frontend/generated/com/xor/holdall/data/model/user/customer/business/TeamMemberRequest';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import {TeamMemberRequestEndpoint, UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import './business-affiliation';
import './my-orders';
import './user-profile';

@customElement('my-account-view')
export class MyAccount extends View implements BeforeEnterObserver {
  @state()
  showProfile: boolean = false;

  @state()
  showOrders: boolean = true;

  @state()
  showTeamMembers: boolean = false;

  @state()
  showParentAccount: boolean = false;

  currentCustomerInfo: Customer = {} as Customer;

  @state()
  receivedRequests: TeamMemberRequest[] = [];

  @state()
  sentRequests: TeamMemberRequest[] = [];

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
                class="cursor-pointer border-b mb-m pt-m ${this.showProfile ? 'text-primary' : ''}"
                @click=${() => {
                  this.showProfile = true;
                  this.showOrders = false;
                  this.showParentAccount = false;
                  this.showTeamMembers = false;
                }}
              >
                Profile
              </li>
              <li
                class="cursor-pointer border-b mb-m pt-m ${this.showOrders ? 'text-primary' : ''}"
                @click=${() => {
                  this.showProfile = false;
                  this.showOrders = true;
                  this.showParentAccount = false;
                  this.showTeamMembers = false;
                }}
              >
                Orders
              </li>
              <!-- ${
                this.currentUserBusiness
                  ? html`<li
                      class="cursor-pointer border-b mb-m pt-m ${this.showTeamMembers ? 'text-primary' : ''}"
                      @click=${() => {
                        this.showProfile = false;
                        this.showOrders = false;
                        this.showParentAccount = false;
                        this.showTeamMembers = true;
                      }}
                    >
                      Members
                    </li>`
                  : html`<li
                      class="cursor-pointer border-b mb-m pt-m ${this.showParentAccount ? 'text-primary' : ''}"
                      @click=${() => {
                        this.showProfile = false;
                        this.showOrders = false;
                        this.showParentAccount = true;
                        this.showTeamMembers = false;
                      }}
                    >
                      Business
                    </li>`
              }
            </ul> -->
          </div>
          <div class="flex flex-col ml-l flex-1 info-container">
            <div class="p-l ${this.showProfile ? '' : 'hidden'}">
              <profile-view></profile-view>
            </div>
            <div class="p-l ${this.showOrders ? '' : 'hidden'}">
              <my-orders-view></my-orders-view>
            </div>
            <div class="p-l ${this.showTeamMembers ? '' : 'hidden'}">
              <div class="orders-container shadow-xs flex flex-col p-l">
                <div class="flex flex-row items-center justify-end gap-l mb-m">
                  <div class="flex flex-col flex-1">
                    <vaadin-email-field
                      id="member-email-field"
                      placeholder="Enter member email-ID e.g member@gmail.com"
                      error-message="Please enter valid email address"
                      @value-changed=${(evt: CustomEvent) => (this.sendMemberEmail = evt.detail.value)}
                    ></vaadin-email-field>

                    <div class="${this.childAccountError.length > 0 ? '' : 'hidden'}"></div>
                  </div>
                  <vaadin-button class="mt-xs" theme="primary" @click="${() => this.sendChildRequest()}"
                    >Send request</vaadin-button
                  >
                </div>
                <div>
                  ${
                    this.sentRequests.length > 0
                      ? html`<vaadin-grid .items="${this.sentRequests}">
                          <vaadin-grid-column
                            header="Customer"
                            .renderer="${this.customerRenderer}"
                            flex-grow="1"
                          ></vaadin-grid-column>
                          <vaadin-grid-column
                            header="Date"
                            .renderer="${this.dateRenderer}"
                            auto-width
                            flex-grow="1"
                          ></vaadin-grid-column>
                          <vaadin-grid-column
                            header="Status"
                            .renderer="${this.statusRenderer}"
                            flex-grow="0"
                            auto-width
                          ></vaadin-grid-column>
                        </vaadin-grid>`
                      : html`<div class="bg-primary-10 p-l border border-primary-50">
                          <h4 class="text-primary">You have not associated any accounts yet!</h4>
                        </div>`
                  }
                </div>
              </div>
            </div>
            <div class="p-l ${this.showParentAccount ? '' : 'hidden'}">
              <div class="orders-container shadow-xs flex flex-col">
                <ul class="list-none">
                  ${this.receivedRequests.map((req) =>
                    req.approvalStatus === ApprovalStatus.PENDING_FOR_APPROVAL
                      ? html`<li>
                          <div class="border-b mb-m flex flex-row">
                            <div class="flex-1">
                              <h4>
                                From:
                                ${req.fromEntity?.businessAdmin!.firstName +
                                ' ' +
                                req.fromEntity?.businessAdmin!.lastName +
                                ' - ' +
                                req.fromEntity!.businessName}
                              </h4>
                              <h5>On: ${DateFormatter.formatDateFromStr(req.toEntity?.creationDate!)}</h5>
                              <div class="mt-s mb-s">
                                <span theme="badge">${req.approvalStatus}</span>
                              </div>
                            </div>
                            <div class="mb-m">
                              <vaadin-button theme="primary" @click=${(evt: CustomEvent) => this.approveRequest(req)}>
                                Approve
                              </vaadin-button>
                              <vaadin-button theme="primary error"> Reject </vaadin-button>
                            </div>
                          </div>
                        </li>`
                      : html``
                  )}

                  <div class="p-l pl-0">
                    <business-affiliation-view></business-affiliation-view>
                  </div>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>
    `;
  }

  async approveRequest(req: TeamMemberRequest) {
    const result = await TeamMemberRequestEndpoint.approveRequest(req);
    if (result.result) {
      showNotification('You are part of ' + req.fromEntity?.businessName + ' team now!', {
        duration: 4000,
        position: 'top-center',
        theme: 'success',
      });
      this.refreshCustomerData();
    } else {
      showNotification('Some problem occured please retry!', {
        duration: 4000,
        position: 'top-center',
        theme: 'error',
      });
    }
  }

  async sendChildRequest() {
    if (this.sendingChildRequest) {
      return;
    }

    if ((this.memberEmailField as HTMLInputElement).hasAttribute('invalid')) {
      return;
    }

    if (!this.sendMemberEmail || this.sendMemberEmail.length < 0) {
      showNotification('Please enter member email', {
        duration: 4000,
        position: 'top-center',
        theme: 'error',
      });
      return;
    }

    if (this.sendMemberEmail === this.currentCustomerInfo.username) {
      showNotification(
        'This Email address is registered with your own account, please enter different email address.',
        {
          duration: 4000,
          position: 'top-center',
          theme: 'error',
        }
      );
      return;
    }

    const result = await TeamMemberRequestEndpoint.sendRequest(this.sendMemberEmail);
    if (result.result) {
      showNotification('Request successfully sent please wait for member to approve it!', {
        duration: 4000,
        position: 'top-center',
        theme: 'success',
      });
      this.clearChildAccountForm();
    } else {
      showNotification(result.message!, {
        duration: 4000,
        position: 'top-center',
        theme: 'error',
      });
    }

    this.sendingChildRequest = false;
  }

  clearChildAccountForm() {
    (this.memberEmailField as HTMLInputElement).value = '';
    this.sendMemberEmail = '';
    this.childAccountError = '';
  }

  private customerRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<TeamMemberRequest>) => {
    const person = model.item;
    render(
      html`
        <vaadin-horizontal-layout style="align-items: center;" theme="spacing">
          <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
            <span> ${person.toEntity!.firstName} ${person.toEntity!.lastName} </span>
            <span style="font-size: var(--lumo-font-size-s); color: var(--lumo-secondary-text-color);">
              ${person.toEntity!.username}
            </span>
            <span style="font-size: var(--lumo-font-size-s); color: var(--lumo-secondary-text-color);">
              ${person.toEntity!.mobileNo}
            </span>
          </vaadin-vertical-layout>
        </vaadin-horizontal-layout>
      `,
      root
    );
  };

  private dateRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<TeamMemberRequest>) => {
    const request = model.item;
    render(html` <span>${DateFormatter.formatDateFromStr(request.creationDate!)}</span> `, root);
  };

  private statusRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<TeamMemberRequest>) => {
    const request = model.item;
    render(
      html`
        <span theme="badge ${request.approvalStatus === ApprovalStatus.APPROVED ? 'success' : 'error'}"
          >${request.approvalStatus}</span
        >
      `,
      root
    );
  };

  async refreshCustomerData() {
    this.currentCustomerInfo = await UserInfoEndpoint.getCurrentCustomerInfo();
    this.currentUserBusiness = await UserInfoEndpoint.getCurrentBusinessInfo();
    this.sentRequests = await TeamMemberRequestEndpoint.getAllSentRequestsForCurrentUser();
    this.receivedRequests = await TeamMemberRequestEndpoint.getAllReceivedRequestsForCurrentUser();
  }

  async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
    if (!appStore.loggedIn) {
      return _commands.redirect('/login-register');
    }

    await this.refreshCustomerData();
    return;
  }
}
