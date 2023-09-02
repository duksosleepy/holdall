import {customElement, state} from 'lit/decorators.js';
import {View} from "Frontend/view";
import {html} from "lit";
import ProductUnit from "Frontend/generated/com/xor/holdall/data/model/product/masters/ProductUnit";
import TaxClass from "Frontend/generated/com/xor/holdall/data/model/product/masters/TaxClass";
import {Binder, field} from "@hilla/form";
import {
    AdminSalesOrderEndpoint,
    ApplicationSettingsEndpoint,
    ProductUnitEndpoint,
    TaxClassEndpoint
} from "Frontend/generated/endpoints";
import {FormLayoutResponsiveStep} from "@vaadin/form-layout";
import "@vaadin/text-field";
import "@vaadin/combo-box";
import "@vaadin/button";
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import ApplicationSettings from "Frontend/generated/com/xor/holdall/data/model/settings/ApplicationSettings";
import ApplicationSettingsModel from "Frontend/generated/com/xor/holdall/data/model/settings/ApplicationSettingsModel";
import DispatchCarrier from "Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrier";
import DispatchCarrierModel from "Frontend/generated/com/xor/holdall/data/model/carrier/DispatchCarrierModel";
import {translate} from "lit-translate";

@customElement('application-settings-editor')
export class ApplicationSettingsEditor extends View {
    @state()
    units: ProductUnit[] = [];

    @state()
    taxClasses: TaxClass[] = [];

    @state()
    dispatchCarriers: DispatchCarrier[] = [];

    private binder = new Binder<ApplicationSettings, ApplicationSettingsModel>(this, ApplicationSettingsModel);

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        // Use one column by default
        {minWidth: 0, columns: 1},
        // Use two columns, if layout's width exceeds 500px
        {minWidth: '500px', columns: 1},
    ];

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-col", "flex-1", "p-m", "gap-m", "overflow-auto");
        this.units = await ProductUnitEndpoint.list("");
        this.taxClasses = await TaxClassEndpoint.list("");
        this.dispatchCarriers = await AdminSalesOrderEndpoint.getAllAvailableCarriers();

        let settings = await ApplicationSettingsEndpoint.getApplicationSettings();
        if (settings) {
            this.binder.read(settings);
        }
    }

    async updateAppSettings() {
        let valid = await this.binder.validate();
        if (valid.length > 0) {
            return;
        }

        let updatedSettings = this.binder.value;
        let result = await ApplicationSettingsEndpoint.updateSettings(updatedSettings);
        if (result.result) {
            AppNotification.showSuccess("Settings successfully updated!");
        }
    }

    protected render(): unknown {
        return html`
            <div class="flex flex-col bg-base p-m shadow-xs rounded-s">
                <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                    <vaadin-combo-box ${field(this.binder.model.defaultUnit)} item-label-path="unit"
                                      .items="${this.units}" label=${translate('settings.default-unit')}></vaadin-combo-box>
                    <vaadin-combo-box ${field(this.binder.model.defaultTaxClass)} item-label-path="name"
                                      .items="${this.taxClasses}" label=${translate('settings.default-tax-class')}></vaadin-combo-box>
                    <vaadin-combo-box ${field(this.binder.model.defaultDispatchCarrier)} item-label-path="name"
                                      .items="${this.dispatchCarriers}"
                                      label=${translate('settings.default-dispatch-carrier')}></vaadin-combo-box>
                    <vaadin-text-field ${field(this.binder.model.defaultDescriptionTitle)}
                                       label=${translate('settings.default-product-title')}></vaadin-text-field>
                    <vaadin-checkbox class="mt-m"
                                     ${field(this.binder.model.showSystemGeneratedNewArrivalsProductSlider)}
                                     label="Display system generated 'New Arrivals' slider on landing page"></vaadin-checkbox>
                    <vaadin-checkbox class="mt-xs"
                                     ${field(this.binder.model.showSystemGeneratedTopSellingProductSlider)}
                                     label="Display system generated 'Top Selling' slider on landing page"></vaadin-checkbox>
                    <vaadin-checkbox class="mt-xs" ${field(this.binder.model.showFeaturedProductSlider)}
                                     label="Display system generated 'Featured Products' slider on landing page"></vaadin-checkbox>

                    <vaadin-number-field ${field(this.binder.model.lowStockThreshold)}
                                         label="Product Low stock threshold"></vaadin-number-field>
                </vaadin-form-layout>
            </div>
            <div class="flex flex-col bg-base p-m shadow-xs rounded-s">
                <vaadin-checkbox class="mt-xs mb-m" ${field(this.binder.model.enableLoyaltyProgram)}
                                 label="Enable loyalty points redemption"></vaadin-checkbox>

                <h4>
                    ${translate('settings.loyalty-point-setting')}
                </h4>
                <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                    <vaadin-number-field ${field(this.binder.model.loyaltyPointsConversionForCustomer)}
                                         label="How much loyalty points customer get for purchase of ${CommonUIUtils.formatToCurrencyStandard(1)}"></vaadin-number-field>
                    <vaadin-number-field ${field(this.binder.model.loyaltyPointsRedemptionConversionForCustomer)}
                                         label=${translate('settings.value-of-1')}></vaadin-number-field>
                    <vaadin-number-field ${field(this.binder.model.maxLoyaltyPointsRedemptionSingleOrderCustomer)}
                                         label=${translate('settings.max-loyalty-point')}></vaadin-number-field>
                </vaadin-form-layout>
            </div>
            <div class="flex flex-col bg-base p-m shadow-xs rounded-s">
                <h4>
                    Loyalty Points Settings - Agency
                </h4>
                <vaadin-form-layout .responsiveSteps="${this.responsiveSteps}">
                    <vaadin-number-field ${field(this.binder.model.loyaltyPointsConversionForAgency)}
                                         label="How much loyalty points agency get for purchase of ${CommonUIUtils.formatToCurrencyStandard(1)}"></vaadin-number-field>
                    <vaadin-number-field ${field(this.binder.model.loyaltyPointsRedemptionConversionForAgency)}
                                         label=${translate('settings.value-of-1')}></vaadin-number-field>
                    <vaadin-number-field ${field(this.binder.model.maxLoyaltyPointsRedemptionSingleOrderAgency)}
                                         label=${translate('settings.max-loyalty-point')}></vaadin-number-field>
                </vaadin-form-layout>
            </div>
            <div class="flex gap-m p-m shadow-xs rounded-s bg-base justify-end">
                <vaadin-button theme="primary" @click="${() => {
                    this.updateAppSettings();
                }}">Update Settings
                </vaadin-button>
            </div>
        `;
    }


}