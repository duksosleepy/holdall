import "@vaadin/text-field";
import "@vaadin/button";
import {customElement, state} from "lit/decorators.js";
import {AnimationBase, AppComponent} from "Frontend/view";
import {html} from "lit";
import {Router} from "@vaadin/router";
import {translate} from "lit-translate";

@customElement('search-wrapper')
export class SearchWrapper extends AnimationBase {

    @state()
    searchTerm: string = '';

    render() {
        return html`
            <div class="w-full h-full bg-contrast-80 flex flex-col pt-xl justify-center gap-m">
                <div class="flex gap-m p-l justify-center items-center">
                    <vaadin-text-field
                            theme="search-field"
                            class="w-full"
                            placeholder="${translate("global.search-p")}"
                            @value-changed=${(evt: CustomEvent) => {
                                this.searchTerm = evt.detail.value;
                            }}
                            .value="${this.searchTerm}"
                            @keydown=${(evt: KeyboardEvent) => {
                                if (evt.key === 'Enter' && this.searchTerm && this.searchTerm.length > 0) {
                                    this.searchShop();
                                }
                                if (evt.key === 'Escape') {
                                    this.hideWrapper();
                                }
                            }}>
                        <vaadin-icon theme="search-field-icon" class="text-xs" slot="suffix"
                                     icon="vaadin:search" @click="${() => this.searchShop()}"></vaadin-icon>
                    </vaadin-text-field>
                    <vaadin-button theme="primary error"  @click="${() => {
                        this.hideWrapper();
                    }}">${translate("global.close")}</vaadin-button>
                </div>
                <div class="flex-1"></div>
               
            </div>
        `;
    }

    searchShop() {
        if (!this.searchTerm || this.searchTerm.length <= 0) {
            return;
        }

        Router.go('/shop/' + this.searchTerm);
        this.searchTerm = '';
        this.hideWrapper();
    }

    connectedCallback() {
        super.connectedCallback();
        this.classList.add("fixed", "w-full", "h-full", "top-0");
        this.style.transition = "opacity 0.2s ease"
        this.style.zIndex = "-500";
        this.style.opacity = "0";
    }

    private hideWrapper() {
        this.style.zIndex = "-500";
        this.style.opacity = "0";
    }

    public showWrapper() {
        this.style.opacity = "1";
        this.style.zIndex = "500";
    }
}
