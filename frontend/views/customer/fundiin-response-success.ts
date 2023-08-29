import '@vaadin/button';
import '@vaadin/integer-field';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import "../landing/components/bread-crumb-component";

@customElement('fundiin-response-success')
export class FundiinResponseSuccess extends View {

    @state()
    processingPayment: boolean = true;

    render() {
        return html`
            <div class="container min-h-70vh flex items-center justify-center">
                <div class="flex flex-col content-center items-center p-l m-l">
                    <h1 class="m-0 mb-m text-success">
                        <vaadin-icon icon="vaadin:check-circle"></vaadin-icon>
                    </h1>
                    <h2 class="text-success">Thank you for your order!</h2>
                    <span class="text-success">Your order is placed</span>
                    <span class="text-success">Your can use order no and track your order here <a
                            href="/track_order">Track Order</a></span>
                </div>
            </div>`;
    }

    connectedCallback() {
        super.connectedCallback();
        this.scrollToTop();
    }
}