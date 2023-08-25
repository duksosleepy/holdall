import {customElement, state} from 'lit/decorators.js';
import {View} from "Frontend/view";
import {html} from "lit";
import {Binder, field} from "@hilla/form";
import {FormLayoutResponsiveStep} from "@vaadin/form-layout";
import "@vaadin/text-field";
import "@vaadin/password-field";
import "@vaadin/combo-box";
import "@vaadin/button";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import VNPostDispatchCarrier from "Frontend/generated/com/xor/holdall/data/model/carrier/VNPostDispatchCarrier";
import VNPostDispatchCarrierModel
    from "Frontend/generated/com/xor/holdall/data/model/carrier/VNPostDispatchCarrierModel";
import {VNPostDispatchCarrierEndpoint} from "Frontend/generated/endpoints";

@customElement('vnpost-dispatch-carrier-settings')
export class VnPostDispatchCarrierSettings extends View {

    @state()
    processioningData = false;

    @state()
    vnPostAPISettings: VNPostDispatchCarrier | undefined = undefined;

    private binder = new Binder<VNPostDispatchCarrier, VNPostDispatchCarrierModel>(this, VNPostDispatchCarrierModel);

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '500px', columns: 1},
    ];

    constructor() {
        super();

        this.binder.for(this.binder.model.username).addValidator({
            message: 'Please enter valid username',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.password).addValidator({
            message: 'Please enter valid password',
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
                    <vaadin-text-field ${field(this.binder.model.username)}
                                       label="Username"></vaadin-text-field>
                    <vaadin-password-field ${field(this.binder.model.password)}
                                       label="Password"></vaadin-password-field>
                    <vaadin-text-field ${field(this.binder.model.customerCode)}
                                       label="Customer Code"></vaadin-text-field>
                    <vaadin-checkbox class="mt-m"
                                     ${field(this.binder.model.showOnCheckout)}
                                     label="Show on checkout?"></vaadin-checkbox>
                </vaadin-form-layout>
                <div class="flex gap-m p-m justify-end">
                    <vaadin-button theme="primary" @click="${() => {
                        this.updateVNPostAPISetting().then();
                    }}">Update Settings
                    </vaadin-button>
                </div>
            </div>
        `;
    }


    private async updateVNPostAPISetting() {
        if (this.processioningData) {
            return;
        }

        this.processioningData = true;
        const valid = await this.binder.validate();
        if (valid.length == 1 && valid[0].property !== "name") {
            this.processioningData = false;
            return;
        }

        let gatewayDetails = this.binder.value;
        gatewayDetails.approvalStatus = ApprovalStatus.APPROVED;
        gatewayDetails.name = "VNPost";

        let result = await VNPostDispatchCarrierEndpoint.save(gatewayDetails)
        if (result && result.result) {
            AppNotification.showSuccess("VNPost Successfully configured.")
        }

        this.processioningData = false;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.vnPostAPISettings = await VNPostDispatchCarrierEndpoint.getVNPostCarrier();
        console.warn(this.vnPostAPISettings);
        if (this.vnPostAPISettings) {
            this.binder.read(this.vnPostAPISettings);
        }
    }
}