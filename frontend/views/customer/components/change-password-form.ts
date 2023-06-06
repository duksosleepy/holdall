import {CustomerEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {AppComponent} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import '@vaadin/password-field';
import {isLoggedIn} from "Frontend/login/auth";

@customElement('change-password-form')
export class ChangePasswordForm extends AppComponent {
  public static ON_SAVE_EVENT = 'on-save';
  public static ON_CANCEL_EVENT = 'on-cancel';
  public static ON_ERROR_EVENT = 'on-error';
  public static ON_ERROR_RESET_EVENT = 'on-error-reset';

  @state()
  newPassword: string = '';

  @state()
  confirmPassword: string = '';

  @state()
  oldPassword: string = '';

  @query('#old-password-field')
  oldPasswordField: any;

  @query('#new-password-field')
  newPasswordField: any;

  @query('#confirm-password-field')
  confirmPasswordField: any;

  savingPassword: boolean = false;

  render() {
    return html` <vaadin-vertical-layout style="align-items: stretch; height: 100%;">
      <header
        class="draggable"
        style="border-bottom: 1px solid var(--lumo-contrast-10pct); padding: var(--lumo-space-m) var(--lumo-space-l);"
      >
        <h2
          style="font-size: var(--lumo-font-size-xl); font-weight: 600; line-height: var(--lumo-line-height-xs); margin: 0;"
        >
          Create new shipping address
        </h2>
      </header>
      <vaadin-scroller scroll-direction="vertical" style="padding: var(--lumo-space-l);">
        <vaadin-vertical-layout
          aria-labelledby="personal-title"
          role="region"
          style="align-items: stretch; margin-bottom: var(--lumo-space-m);"
        >
          <vaadin-password-field
            id="old-password-field"
            label="Old Password"
            @value-changed="${(evt: CustomEvent) => (this.oldPassword = evt.detail.value)}"
            required
            error-message="Please enter valid password"
          ></vaadin-password-field>
          <vaadin-password-field
            id="new-password-field"
            label="New Password"
            @value-changed="${(evt: CustomEvent) => (this.newPassword = evt.detail.value)}"
            required
            error-message="Please enter valid password"
          ></vaadin-password-field>
          <vaadin-password-field
            id="confirm-password-field"
            label="Confirm Password"
            @value-changed="${(evt: CustomEvent) => {
              this.confirmPassword = evt.detail.value;
              this.checkConfirmPassword();
            }}"
            required
            error-message="Passwords do not match"
          ></vaadin-password-field>
        </vaadin-vertical-layout>
      </vaadin-scroller>
      <footer
        style="min-height: auto;height:auto;background-color: var(--lumo-contrast-5pct); padding: var(--lumo-space-s) var(--lumo-space-m); text-align: right;"
      >
        <vaadin-button
          theme="tertiary"
          style="margin-inline-end: var(--lumo-space-m);"
          @click="${() => this.canceled()}"
        >
          Cancel
        </vaadin-button>
        <vaadin-button theme="primary" @click="${() => this.updatePassword()}"> Save </vaadin-button>
      </footer>
    </vaadin-vertical-layout>`;
  }

  checkConfirmPassword(): boolean {
    if (this.newPassword === this.confirmPassword) {
      return true;
    }

    if (this.confirmPasswordField) {
      (this.confirmPasswordField as HTMLInputElement).setAttribute('invalid', 'true');
    }

    this.dispatchEvent(new Event(ChangePasswordForm.ON_ERROR_EVENT, { bubbles: true, cancelable: false }));
    return false;
  }

  canceled() {
    this.clearForm();
    this.dispatchEvent(new Event(ChangePasswordForm.ON_CANCEL_EVENT, { bubbles: true, cancelable: false }));
  }

  async updatePassword() {
    this.dispatchEvent(new Event(ChangePasswordForm.ON_ERROR_RESET_EVENT, { bubbles: true, cancelable: false }));
    if (!isLoggedIn()) {
      throw new Error('Invalid usage, please set customer data');
    }

    if (this.savingPassword) {
      return;
    }

    this.savingPassword = true;
    try {
      if (!this.oldPassword || this.oldPassword.length < 5) {
        if (this.oldPasswordField) {
          (this.oldPasswordField as HTMLInputElement).setAttribute('invalid', 'true');
        }
        this.dispatchEvent(new Event(ChangePasswordForm.ON_ERROR_EVENT, { bubbles: true, cancelable: false }));
        return;
      }

      var valid = await CustomerEndpoint.verifyPassword(this.oldPassword);
      if (!valid.result) {
        if (this.oldPasswordField) {
          (this.oldPasswordField as HTMLInputElement).setAttribute('invalid', 'true');
        }
        this.dispatchEvent(new Event(ChangePasswordForm.ON_ERROR_EVENT, { bubbles: true, cancelable: false }));
        return;
      }

      if (!this.newPassword || this.newPassword.length < 5) {
        if (this.newPasswordField) {
          (this.newPasswordField as HTMLInputElement).setAttribute('invalid', 'true');
        }
        this.dispatchEvent(new Event(ChangePasswordForm.ON_ERROR_EVENT, { bubbles: true, cancelable: false }));
        return;
      }

      if (!this.checkConfirmPassword()) {
        this.dispatchEvent(new Event(ChangePasswordForm.ON_ERROR_EVENT, { bubbles: true, cancelable: false }));
        return;
      }

      const result = await CustomerEndpoint.updatePassword(this.oldPassword, this.newPassword);
      if (result) {
        AppNotification.showSuccess('Password successfully added!');
        this.dispatchEvent(new Event(ChangePasswordForm.ON_SAVE_EVENT, { bubbles: true, cancelable: false }));
      }
    } catch (e) {
      this.dispatchEvent(new Event(ChangePasswordForm.ON_ERROR_EVENT, { bubbles: true, cancelable: false }));
      AppNotification.showError('Please correct errors.');
    }

    this.savingPassword = false;
    this.clearForm();
  }

  clearForm() {
    this.savingPassword = false;
    if (this.oldPasswordField) {
      (this.oldPasswordField as HTMLInputElement).removeAttribute('invalid');
    }

    if (this.newPasswordField) {
      (this.newPasswordField as HTMLInputElement).removeAttribute('invalid');
    }

    if (this.confirmPasswordField) {
      (this.confirmPasswordField as HTMLInputElement).removeAttribute('invalid');
    }
    this.dispatchEvent(new Event(ChangePasswordForm.ON_ERROR_RESET_EVENT, { bubbles: true, cancelable: false }));
  }

  connectedCallback(): void {
    super.connectedCallback();
    this.clearForm();
  }
}
