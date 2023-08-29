import {customElement, state} from 'lit/decorators.js';
import {View} from "Frontend/view";
import {html} from "lit";
import {Binder, field} from "@hilla/form";
import {FormLayoutResponsiveStep} from "@vaadin/form-layout";
import "@vaadin/text-field";
import "@vaadin/combo-box";
import "@vaadin/button";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import VNPayPaymentGateway from "Frontend/generated/com/xor/holdall/data/model/settings/VNPayPaymentGateway";
import VNPayPaymentGatewayModel from "Frontend/generated/com/xor/holdall/data/model/settings/VNPayPaymentGatewayModel";
import {FundiinPaymentGatewayEndpoint, VNPayPaymentGatewayEndpoint} from "Frontend/generated/endpoints";
import FundiinPaymentGateway from "Frontend/generated/com/xor/holdall/data/model/settings/FundiinPaymentGateway";
import FundiinPaymentGatewayModel
    from "Frontend/generated/com/xor/holdall/data/model/settings/FundiinPaymentGatewayModel";

@customElement('fundiin-payment-gateway-settings')
export class FundiinPaymentGatewaySettings extends View {

    @state()
    processioningData = false;

    @state()
    gateway: FundiinPaymentGateway | undefined = undefined;

    private binder = new Binder<FundiinPaymentGateway, FundiinPaymentGatewayModel>(this, FundiinPaymentGatewayModel);

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '500px', columns: 1},
    ];

    constructor() {
        super();

        this.binder.for(this.binder.model.clientId).addValidator({
            message: 'Please enter valid clientId',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.merchantId).addValidator({
            message: 'Please enter valid merchantId',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.secretKey).addValidator({
            message: 'Please enter valid hash secrete key',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });
    }

    protected render(): unknown {
        return html`
            <div class="flex flex-col bg-base p-m shadow-xs rounded-s">
                <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                    <vaadin-text-field ${field(this.binder.model.clientId)}
                                       label="Client Id"></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.merchantId)}
                                       label="Merchant Id"></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.secretKey)}
                                       label="Secret Key"></vaadin-text-field>
                    <vaadin-checkbox class="mt-m"
                                     ${field(this.binder.model.productionActive)}
                                     label="Production Mode Active?"></vaadin-checkbox>
                    <vaadin-checkbox class="mt-m"
                                     ${field(this.binder.model.showOnCheckout)}
                                     label="Show on checkout?"></vaadin-checkbox>
                </vaadin-form-layout>
            </div>
            <div class="flex gap-m p-m shadow-xs rounded-s bg-base justify-end">
                <vaadin-button theme="primary" @click="${() => {
                    this.updateGateway().then();
                }}">Update Settings
                </vaadin-button>
            </div>
        `;
    }


    private async updateGateway() {
        if (this.processioningData) {
            return;
        }

        this.processioningData = true;
        const valid = await this.binder.validate();
        if (valid.length == 1 && valid[0].property !== "paymentMethod") {
            console.warn(valid);
            this.processioningData = false;
            return;
        }

        let gatewayDetails = this.binder.value;
        gatewayDetails.approvalStatus = ApprovalStatus.APPROVED;
        gatewayDetails.paymentMethod = "Fundiin";

        let result = await FundiinPaymentGatewayEndpoint.save(gatewayDetails)
        if (result && result.result) {
            AppNotification.showSuccess("Fundiin Gateway Successfully configured.")
        }

        this.processioningData = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.gateway = await FundiinPaymentGatewayEndpoint.getFundiinPaymentGateway();
        console.warn(this.gateway);
        if (this.gateway) {
            this.binder.read(this.gateway);
        }
    }
}