import '@vaadin/button';
import '@vaadin/integer-field';
import {Router} from '@vaadin/router';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import "../landing/components/bread-crumb-component";

@customElement('fundiin-response-failed')
export class FundiinResponseFailed extends View {

    render() {
        return html`
            <div class="container min-h-70vh flex items-center justify-center">
                <div class="flex flex-col content-center items-center p-l m-l">
                    <h1 class="m-0 mb-m text-error">
                        <vaadin-icon icon="vaadin:close-circle"></vaadin-icon>
                    </h1>
                    <h1 class="m-0">Sorry! Your payment has failed.</h1>
                    <vaadin-button theme="primary" @click="${() => Router.go('/shop')}">Browse Products
                    </vaadin-button>
                </div>
            </div>`;

    }

    connectedCallback() {
        super.connectedCallback();
        this.scrollToTop();
    }
}