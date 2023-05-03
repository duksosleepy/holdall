import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';

@customElement('bread-crumb-component')
export class BreadCrumbComponent extends AnimationBase {

    @state()
    crumbText = '';

    render() {
        return html`
            <div class="bg-contrast-50">
                <div class="container">
                    <div class="p-m">
                        <h3 class="m-0 text-primary-contrast uppercase"><a href="/" class="text-primary-contrast">
                            Home </a> > ${this.crumbText}</h3>
                    </div>
                </div>
            </div>
        `;
    }

    connectedCallback(): void {
        super.connectedCallback();
    }
}
