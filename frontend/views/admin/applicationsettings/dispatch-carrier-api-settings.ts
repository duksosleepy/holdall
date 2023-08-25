import {customElement, state} from 'lit/decorators.js';
import {View} from "Frontend/view";
import {html} from "lit";
import "@vaadin/text-field";
import "@vaadin/combo-box";
import "@vaadin/button";
import "./vnpost-dispatch-carrier-settings"

@customElement('dispatch-carrier-api-editor')
export class DispatchCarrierApiSettings extends View {
    async connectedCallback() {
        super.connectedCallback();
        this.classList.add("flex", "flex-col", "flex-1", "p-m", "gap-m", "overflow-auto");
    }

    protected render() {
        return html`
            <vaadin-tabsheet>
                <vaadin-tabs slot="tabs">
                    <vaadin-tab id="vnpost-tab">VNPost</vaadin-tab>
                </vaadin-tabs>

                <div tab="vnpost-tab">
                    <vnpost-dispatch-carrier-settings></vnpost-dispatch-carrier-settings>
                </div>
            </vaadin-tabsheet>
        `;
    }
}