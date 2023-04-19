import {html, LitElement} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {login} from './auth';
import {AfterEnterObserver, Router, RouterLocation} from '@vaadin/router';
import {LoginResult} from '@hilla/frontend';
import '@vaadin/login';
import {appStore} from 'Frontend/stores/app-store';

@customElement('login-view')
export class LoginView extends LitElement implements AfterEnterObserver {
    @state()
    private error = false;

    // the url to redirect to after a successful login
    private returnUrl = '/secured/dashboard';
    private returnUrlWarehouseEmployee = '/secured/new-sales-order-view';
    private returnUrlWarehouseManager = '/secured/new-sales-order-view';

    render() {
        return html`
            <vaadin-login-overlay
                    opened
                    title="Holdall"
                    description="Enter your details to login"
                    .error="${this.error}"
                    @login="${this.login}"
            >
            </vaadin-login-overlay>
        `;
    }

    async login(event: CustomEvent): Promise<LoginResult> {
        this.error = false;
        // use the login helper method from auth.ts, which in turn uses
        // Vaadin provided login helper method to obtain the LoginResult
        const result = await login(event.detail.username, event.detail.password);
        this.error = result.error;

        if (!result.error) {
            this.onSuccess(result);
        }

        return result;
    }

    onAfterEnter(location: RouterLocation) {
        this.returnUrl = location.redirectFrom || this.returnUrl;
    }

    private onSuccess = (_: LoginResult) => {
        try {
            appStore.loggedIn = true;
            appStore.updateCurrentUser().then(() => {
                if (appStore.isWarehouseManager) {
                    console.warn(this.returnUrlWarehouseManager);
                    Router.go(this.returnUrlWarehouseManager);
                } else if (appStore.isWarehouseEmployee) {
                    console.warn(this.returnUrlWarehouseManager);
                    Router.go(this.returnUrlWarehouseEmployee);
                } else if (appStore.isBackendUser) {
                    Router.go(this.returnUrl);
                }

            });
        } catch (e) {
        }
    };
}