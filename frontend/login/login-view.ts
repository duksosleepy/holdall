import {html, LitElement} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {login} from './auth';
import {AfterEnterObserver, Router, RouterLocation} from '@vaadin/router';
import {LoginResult} from '@hilla/frontend';
import '@vaadin/login';
import {appStore} from 'Frontend/stores/app-store';
import {LoginOverlay} from "@vaadin/login";

@customElement('login-view')
export class LoginView extends LitElement implements AfterEnterObserver {
    @state()
    private error = false;

    @query('vaadin-login-overlay')
    private loginOverlay!: LoginOverlay;

    // the url to redirect to after a successful login
    private returnUrl = '/secured/dashboard';
    private returnUrlWarehouseEmployee = '/secured/delivery-sales-invoice';
    private returnUrlWarehouseManager = '/secured/delivery-sales-invoice';

    render() {
        return html`
            <vaadin-login-overlay
                    opened
                    title="Holdall"
                    description="Enter your details to login"
                    .error="${this.error}"
                    @login="${this.login}"
                    no-forgot-password
            >
            </vaadin-login-overlay>
        `;
    }

    async login(event: CustomEvent): Promise<LoginResult> {
        this.error = false;
        // use the login helper method from auth.ts, which in turn uses
        // Vaadin provided login helper method to obtain the LoginResult
        const result = await login(event.detail.username, event.detail.password);
        if (!result.error) {
            this.onSuccess(result);
        } else if (this.loginOverlay) {
            this.loginOverlay.i18n = {
                ...this.loginOverlay.i18n,
                errorMessage: {
                    title: result.errorTitle!,
                    message: result.errorMessage!
                }
            };
        }
        this.error = result.error;
        return result;
    }

    onAfterEnter(location: RouterLocation) {
        this.returnUrl = location.redirectFrom || this.returnUrl;
    }

    private onSuccess = (_: LoginResult) => {
        try {
            appStore.updateCurrentUser().then(() => {
                if (appStore.isWarehouseManager) {
                    Router.go(this.returnUrlWarehouseManager);
                } else if (appStore.isWarehouseEmployee) {
                    Router.go(this.returnUrlWarehouseEmployee);
                } else if (appStore.isBackendUser) {
                    Router.go(this.returnUrl);
                }

            });
        } catch (e) {
        }
    };
}