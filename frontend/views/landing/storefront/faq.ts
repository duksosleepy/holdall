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
      <bread-crumb-component .crumbText="${'FAQs'}"></bread-crumb-component>
      ${this.faqs && this.faqs.length > 0
        ? html`<div class="container">
            <div class="flex flex-col pt-xl pb-xl">
              ${this.faqs.map(
                (faq) => html`<vaadin-details>
                  <div slot="summary"><h4>${faq.question}</h4></div>
                  <div class="pt-m pb-m">${unsafeHTML(faq.answer)}</div>
                </vaadin-details>`
              )}
            </div>
          </div>`
        : html``}`;
  }

  async connectedCallback() {
    super.connectedCallback();
    this.faqs = await FAQEndpoint.getFaqs();
  }
}
