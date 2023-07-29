import {LoginResult} from '@hilla/frontend';
import '@vaadin/button';
import '@vaadin/icon';
import '@vaadin/icons';
import {Router} from '@vaadin/router';
import '@vaadin/text-field';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import {RecaptchaEndpoint, UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {login} from 'Frontend/login/auth';
import {appStore} from 'Frontend/stores/app-store';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {load, ReCaptchaInstance} from 'recaptcha-v3';

@customElement('login-register-component')
export class LoginRegisterComponent extends View {
    email: string = '';
    password: string = '';

    @state()
    error = false;

    @query('#email')
    emailField: any;

    @query('#password')
    passwordField: any;

    @state()
    showPasswordExpired = false;

    recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;

    private communicating = false;

    render() {
        return html`
            ${this.showPasswordExpired
                    ? html`
                        <div class="bg-error-10 border border-error-50 p-l text-error text-center">
                            <h3 class="text-error">Your password has expired</h3>
                            <span class="text-l"
                            >We have sent you an email with a password reset link, please check your <strong>INBOX</strong> or
                <strong>SPAM</strong> folder.</span
                            >
                        </div>
                    `
                    : ''}
            <div></div>
            <div class="overlay flex justify-start items-start flex-1 m-xl shadow-s rounded-l p-xxxl">
                <div class="flex shadow-l rounded-l login-box m-xl">
                    <div class="flex flex-col w-full">
                        <div class="header p-xl border-b border-contrast-20 text-center flex flex-col gap-l justify-center items-center">
                            <img src="/icons/logo-horizontal.png" alt=""/>
                            <span>Catching Your Journey</span>
                        </div>
                        <div class="login-form flex flex-col bg-base p-l">
                            <div class="bg-error-10 rounded-m ${this.error ? '' : 'hidden'}">
                                <h4 class="text-error m-m">
                                    <vaadin-icon icon="lumo:error"></vaadin-icon>
                                    Incorrect username or password
                                </h4>
                            </div>
                            <input id="csrf" type="hidden"/>
                            <vaadin-text-field
                                    name="username"
                                    placeholder="Email Address"
                                    id="email"
                                    @value-changed=${(evt: CustomEvent) => {
                                        this.email = evt.detail.value;
                                        if (this.email && this.email.length > 0) {
                                            (this.emailField as HTMLInputElement).removeAttribute('invalid');
                                        }
                                    }}
                                    required
                                    @keypress=${(evt: KeyboardEvent) => {
                                        if (evt.code === 'Enter' || evt.code === 'NumpadEnter') {
                                            this.login();
                                        }
                                    }}
                            >
                            </vaadin-text-field>
                            <vaadin-password-field
                                    name="password"
                                    placeholder="Password"
                                    id="password"
                                    @value-changed=${(evt: CustomEvent) => {
                                        this.password = evt.detail.value;
                                        if (this.password && this.password.length > 0) {
                                            (this.passwordField as HTMLInputElement).removeAttribute('invalid');
                                        }
                                    }}
                                    required
                                    @keypress=${(evt: KeyboardEvent) => {
                                        if (evt.code === 'Enter' || evt.code === 'NumpadEnter') {
                                            this.login();
                                        }
                                    }}
                            >
                            </vaadin-password-field>
                            <vaadin-button
                                    part="vaadin-login-submit"
                                    class="mt-m"
                                    theme="primary contained large"
                                    tabindex="0"
                                    @click=${() => this.login()}
                            >Log in
                            </vaadin-button
                            >
                        </div>
                        <hr class="m-m"/>
                        <div class="p-l">
                            <div class="flex gap-l justify-center align-center">
                                <a class="text-secondary" href="/password-recovery-request"> Forgot Password </a>
                                <a class="text-secondary" href="/account-registration"> Create New Account </a>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        `;
    }

    async login() {
        if (this.communicating) {
            return;
        }

        // const token = await this.recaptcha.execute('submit');
        // let valid = await RecaptchaEndpoint.validateToken(token);
        // if (!valid.result) {
        //     AppNotification.showError('Captcha validation failed, Please try again');
        //     this.communicating = false;
        //     return;
        // }

        let expired = await UserInfoEndpoint.isPasswordExpired(this.email);
        if (expired) {
            this.showPasswordExpired = true;
            this.communicating = false;
            return;
        }

        let haveError = false;
        if ((!this.email || this.email.length <= 0) && this.emailField) {
            (this.emailField as HTMLInputElement).setAttribute('invalid', 'true');
            haveError = true;
        } else {
            (this.emailField as HTMLInputElement).removeAttribute('invalid');
        }

        if ((!this.password || this.password.length <= 0) && this.passwordField) {
            (this.passwordField as HTMLInputElement).setAttribute('invalid', 'true');
            haveError = true;
        } else {
            (this.passwordField as HTMLInputElement).removeAttribute('invalid');
        }

        if (haveError) {
            this.communicating = false;
            return;
        }

        const result = await login(this.email, this.password);
        this.error = result.error;

        if (!result.error) {
            this.communicating = false;
            this.onSuccess(result);
        }

        this.communicating = false;
    }

    reset() {
        this.email = '';
        this.password = '';
        (this.emailField as HTMLInputElement).removeAttribute('invalid');
        (this.emailField as HTMLInputElement).value = '';
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "w-full", "h-full", "items-center", "justify-center");
        let siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
        this.recaptcha = await load(siteKey);
    }

    private onSuccess = (_: LoginResult) => {
        appStore.customerLoggedIn();
        Router.go('/');
    };
}