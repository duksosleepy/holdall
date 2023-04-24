import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import './landing/main-menu';
import './landing/main-footer';
import {Layout} from 'Frontend/view';

@customElement('main-layout')
export class MainLayout extends Layout {
    render() {
        return html`
            <main-menu></main-menu>
            <slot></slot>
            <main-footer></main-footer>
        `;
    }

    connectedCallback() {
        super.connectedCallback();
        this.classList.add('block', 'h-full');
    }
}
