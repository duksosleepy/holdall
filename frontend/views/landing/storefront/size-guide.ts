import '@vaadin/accordion';
import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import {ProductGroupEndpoint} from 'Frontend/generated/endpoints';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('size-guide')
export class SizeGuideView extends AnimationBase {
  @state()
  products: ProductGroup[] = [];

  render() {
    return html`<div class="w-full bg-contrast-90 text-primary-contrast">
        <div class="container">
          <div class="w-full p-l">
            <h1 class="m-0 text-primary-contrast">Size Guide</h1>
          </div>
        </div>
      </div>

      ${this.products && this.products.length > 0
        ? html`<div class="container">
            <div class="flex flex-col pt-xl pb-xl">
              <vaadin-accordion>
                ${this.products.map((product) => {
                  if (product.sizeGuide && product.sizeGuide.length > 0) {
                    return html`<vaadin-accordion-panel theme="filled">
                      <div slot="summary"><h3>${product.name}</h3></div>
                      <div class="size-guide-container">
                        <div class="flex flex-col">
                          ${product.sizeGuide.map((media) => {
                            if (!media) {
                              return html``;
                            }

                            return html`<img
                              src="${'app_uploads/media/' + media!.mediaPath!.replace(/^.*[\\\/]/, '')}"
                              alt="${product.name}"
                            />`;
                          })}
                        </div>
                      </div>
                    </vaadin-accordion-panel>`;
                  }

                  return html``;
                })}
              </vaadin-accordion>
            </div>
          </div>`
        : html`<div class="xorapp-page-loading-indicator"></div>`}`;
  }

  async connectedCallback() {
    super.connectedCallback();
    this.products = await ProductGroupEndpoint.getByCategoryIdFullData(-1);
    this.products.sort((p1: ProductGroup, p2: ProductGroup) => {
      return p1.name.localeCompare(p2.name);
    });
  }
}
