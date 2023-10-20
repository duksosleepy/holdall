import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import './landing/main-menu';
import './landing/main-footer';
import {Layout} from 'Frontend/view';
import "./landing/components/chat-component";
import {appStore} from "Frontend/stores/app-store";

@customElement('main-layout')
export class MainLayout extends Layout {
    render() {
        return html`
            <main-menu></main-menu>
            <div id="${appStore.isHomePage ? "main-layout-main-page" : "main-layout-main-page-plus-mt"}">
                <slot></slot>
            </div>
            <main-footer></main-footer>

            <div class="hidden social-fixed flex gap-l flex-col">
                <span class="fa-brands fa-facebook text-xxl" style="font-size: 2rem;"></span>
                <span class="fa-brands fa-linkedin text-xxl" style="font-size: 2rem;"></span>
                <span class="fa-brands fa-instagram text-xxl" style="font-size: 2rem;"></span>
                <span class="fa-brands fa-twitter text-xxl" style="font-size: 2rem;"></span>
            </div>
            
            <chat-component></chat-component>
        `;
    }

    connectedCallback() {
        super.connectedCallback();
        this.classList.add("frontend-layout");
    }
}
