import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('rating-display')
export class RatingDisplay extends AnimationBase {
  @state()
  rating: number = 0;

  render() {
    return html`<div id="stars-display">
      ${this.rating >= 1 ? html`<span class="fa fa-star checked"></span>` : html`<span class="fa fa-star"></span>`}
      ${this.rating >= 2 ? html`<span class="fa fa-star checked"></span>` : html`<span class="fa fa-star"></span>`}
      ${this.rating >= 3 ? html`<span class="fa fa-star checked"></span>` : html`<span class="fa fa-star"></span>`}
      ${this.rating >= 4 ? html`<span class="fa fa-star checked"></span>` : html`<span class="fa fa-star"></span>`}
      ${this.rating >= 5 ? html`<span class="fa fa-star checked"></span>` : html`<span class="fa fa-star"></span>`}
    </div>`;
  }
}
