import Question from 'Frontend/generated/com/xor/holdall/data/model/faq/Question';
import {FAQEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import '@vaadin/details';
import {unsafeHTML} from 'lit-html/directives/unsafe-html.js';

@customElement('faq-page')
export class FAQs extends AnimationBase {
  @state()
  faqs: Question[] = [];

  render() {
    return html`<div class="w-full bg-contrast-90 text-primary-contrast">
        <div class="container">
          <div class="w-full p-l">
            <h1 class="m-0 text-primary-contrast">FAQs</h1>
          </div>
        </div>
      </div>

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
    console.log(this.faqs);
  }
}
