import {customElement, state} from 'lit/decorators.js';
import {View} from "Frontend/view";
import {html} from "lit";
import "@vaadin/text-field";
import "@vaadin/combo-box";
import "@vaadin/button";
import "./vnpay-payment-gateway-settings";
import "./fundiin-payment-gateway-settings";

@customElement('payment-gateways-editor')
export class PaymentGatewaySettings extends View {
    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-col", "flex-1", "p-m", "gap-m", "overflow-auto");
    }

    protected render() {
        return html`
            <vaadin-tabsheet>
                <vaadin-tabs slot="tabs">
                    <vaadin-tab id="vnpay-tab">VNPay</vaadin-tab>
                    <vaadin-tab id="fundiin-tab">Fundiin</vaadin-tab>
                </vaadin-tabs>

                <div tab="vnpay-tab">
                    <vnpay-payment-gateway-settings></vnpay-payment-gateway-settings>
                </div>
                <div tab="fundiin-tab">
                    <fundiin-payment-gateway-settings></fundiin-payment-gateway-settings>
                </div>
            </vaadin-tabsheet>
        `;
    }
}