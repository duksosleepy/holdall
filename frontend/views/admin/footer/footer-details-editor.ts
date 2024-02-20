import {customElement} from 'lit/decorators.js';
import {View} from "Frontend/view";
import {html} from "lit";
import {Binder, field} from "@hilla/form";
import {FooterDetailsEndpoint} from "Frontend/generated/endpoints";
import {FormLayoutResponsiveStep} from "@vaadin/form-layout";
import "@vaadin/text-field";
import "@vaadin/combo-box";
import "@vaadin/button";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {translate} from "lit-translate";
import FooterDetails from "Frontend/generated/com/xor/holdall/data/model/footer/FooterDetails";
import FooterDetailsModel from "Frontend/generated/com/xor/holdall/data/model/footer/FooterDetailsModel";

@customElement('footer-details-editor')
export class ApplicationSettingsEditor extends View {
    private binder = new Binder<FooterDetails, FooterDetailsModel>(this, FooterDetailsModel);

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '500px', columns: 1},
    ];

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-col", "flex-1", "p-m", "gap-m", "overflow-auto");
        let footerDetails = await FooterDetailsEndpoint.getFooterDetails();
        if (footerDetails) {
            this.binder.read(footerDetails);
        }
    }

    async updateAppSettings() {
        let valid = await this.binder.validate();
        if (valid.length > 0) {
            return;
        }

        let updatedSettings = this.binder.value;
        let result = await FooterDetailsEndpoint.updateSettings(updatedSettings);
        if (result.result) {
            AppNotification.showSuccess("Settings successfully updated!");
        }
    }

    protected render(): unknown {
        return html`
            <div class="flex flex-col bg-base p-m shadow-xs rounded-s">
                <h3>Footer Details</h3>
                <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                    <vaadin-text-field ${field(this.binder.model.descriptionText)}
                                       label=${translate('footer.description-text-label')}></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.descriptionTextVn)}
                                       label=${translate('footer.description-text-vn-label')}></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.address)}
                                       label=${translate('global.address')}></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.addressVn)}
                                       label=${translate('global.address') + "-VN"}></vaadin-text-field>
                    <vaadin-email-field ${field(this.binder.model.email)}
                                       label=${translate('customer.email')}></vaadin-email-field>
                    <vaadin-text-field ${field(this.binder.model.tel)}
                                       label=${translate('global.mobile-no')}></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.workingHours)}
                                       label=${translate('global.working-hours')}></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.workingHoursVn)}
                                       label=${translate('global.working-hours-vn')}></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.copyrightNotice)}
                                       label="Copyright Notice"></vaadin-text-field>
                </vaadin-form-layout>
            </div>
            <div class="flex flex-col bg-base p-m shadow-xs rounded-s">
                <h3>Social Links</h3>
                <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                    <vaadin-text-field ${field(this.binder.model.socialLinkIG)}
                                       label="Instagram link"></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.socialLinkFB)}
                                       label="Facebook link"></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.socialLinkYT)}
                                       label="YT link"></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.socialLinkTikTok)}
                                       label="TikTok link"></vaadin-text-field>
                    <vaadin-text-field ${field(this.binder.model.socialLinkLinkedIn)}
                                       label="LinkedIn link"></vaadin-text-field>
                    
                </vaadin-form-layout>
            </div>
            <div class="flex gap-m p-m shadow-xs rounded-s bg-base justify-end">
                <vaadin-button theme="primary" @click="${() => {
                    this.updateAppSettings().then();
                }}">Update Details
                </vaadin-button>
            </div>
        `;
    }


}