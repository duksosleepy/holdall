import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import {unsafeHTML} from "lit-html/directives/unsafe-html.js";

@customElement('bread-crumb-component')
export class BreadCrumbComponent extends AnimationBase {

    @state()
    crumbText = '';

    render() {
        return html`
            <div class="px-xl py-l text-m">
                    <span class="m-0">
                        <a href="/" class="text-secondary">Home </a>&nbsp;/&nbsp;${unsafeHTML(this.crumbText)}</span>
            </div>
        `;
    }

    connectedCallback(): void {
        super.connectedCallback();
    }
}
