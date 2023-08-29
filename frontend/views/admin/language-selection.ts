import {customElement} from 'lit/decorators.js';
import {View} from "Frontend/view";
import {html} from "lit";

import "@vaadin/combo-box"
import {languageStore} from "Frontend/stores/language-store";

@customElement('language-selection')
export class LanguageSelection extends View {
    protected render() {
        return html`
            <vaadin-combo-box id="language-combo">
            </vaadin-combo-box>
        `;
    }

    changeLanguage(lang: 'en' | 'vn') {
        languageStore.changeLocale(lang)
    }
}
