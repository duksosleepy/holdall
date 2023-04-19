import {html, LitElement} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {login} from '../../login/auth';
import {AfterEnterObserver, Router, RouterLocation} from '@vaadin/router';
import {LoginResult} from '@hilla/frontend';
import '@vaadin/login';
import {appStore} from 'Frontend/stores/app-store';

@customElement('customer-login-view')
export class CustomerLoginView extends LitElement implements AfterEnterObserver {
    @state()
    private error = false;

    // the url to redirect to after a successful login
    private returnUrl = '/';

    render() {
        return html`
            <vaadin-login-overlay
                    opened
                    title="Holdall"
                    description="Holdall Online Shop"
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
        appStore.customerLoggedIn().then();
        Router.go(this.returnUrl);
    };
}