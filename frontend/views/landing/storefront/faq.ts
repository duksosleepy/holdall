import Question from 'Frontend/generated/com/xor/holdall/data/model/faq/Question';
import {FAQEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import '@vaadin/details';
import {unsafeHTML} from 'lit-html/directives/unsafe-html.js';
import "../components/bread-crumb-component";

@customElement('faq-page')
export class FAQs extends AnimationBase {
  @state()
  faqs: Question[] = [];

  render() {
    return html`
        <div class="px-xl" id="featured-categories-container-other">
            <img class="object-fit-cover w-full rounded-l main-banner" src="/images/page-headers/faq-header.jpg"
                 alt="FAQ's">

            <div class="p-xl flex justify-center items-center">

                ${this.faqs && this.faqs.length > 0
                        ? html`
                            <div class="flex flex-col py-xl w-700">
                                <h1 class="text-xxxl">FAQ?</h1>
                                ${this.faqs.map(
                                        (faq) => html`
                                            <vaadin-details theme="reverse custom-faq" class="border-b border-contrast-30">
                                                <div slot="summary"><span class="text-body text-xl">${faq.question}</span></div>
                                                <div class="pt-m pb-m text-l">${unsafeHTML(faq.answer)}</div>
                                            </vaadin-details>`
                                )}
                            </div>`
                        : html``}
            </div>
        </div>`;
  }

  async connectedCallback() {
    super.connectedCallback();
    this.faqs = await FAQEndpoint.getFaqs();
  }
}
