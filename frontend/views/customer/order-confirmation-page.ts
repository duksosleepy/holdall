import '@vaadin/button';
import '@vaadin/icon';
import '@vaadin/icons';
import {Router,} from '@vaadin/router';
import {customerCart} from 'Frontend/stores/customer-cart';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('order-confirmation')
export class OrderConfirmation extends View {
    @state()
    processingPayment: boolean = false;

    render() {
        return html`<div class="container">
      <div class="flex flex-col content-center items-center p-l m-l">
        <h1 class="m-0 mb-m text-success"><vaadin-icon icon="vaadin:check-circle"></vaadin-icon></h1>
        <h1 class="m-0">Your Order is Complete!</h1>
        <span class="mb-m">Your will be receiving confirmation email with order details</span>
        <vaadin-button theme="primary" @click="${() => Router.go('/shop')}">Browse More Products</vaadin-button>
      </div>
      <!-- <div class="flex flex-col">
        <h4 class="border-b border-success-50 pb-m">You may be intrested in...</h4>
        <product-item-list .type=${'NEW_ARRIVALS'}></product-item-list>
      </div> -->
    </div>`;
    }

    async connectedCallback() {
        super.connectedCallback();
        customerCart.refreshCart();
        // http://localhost:8080/order-confirmation?payment_id=MOJO2331T05A64445750&payment_status=Credit&payment_request_id=4efaf09ed803479b94c806d1d70afd02
    }
}
