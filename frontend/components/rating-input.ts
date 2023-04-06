import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';

@customElement('rating-input')
export class RatingInput extends AnimationBase {
  private static VALUE_CHANGED_EVENT = 'on-value-change';

  @state()
  rating: number = 0;

  render() {
    return html`<div id="stars">
      <div class="rating-group">
        <input
          disabled
          checked
          class="rating__input rating__input--none"
          name="rating3"
          id="rating3-none"
          value="0"
          type="radio"
        />
        <label aria-label="1 star" class="rating__label" for="rating3-1"
          ><i class="rating__icon rating__icon--star fa fa-star"></i
        ></label>
        <input
          class="rating__input"
          name="rating3"
          id="rating3-1"
          value="1"
          @click=${(evt: CustomEvent) => this.ratingChanged(1)}
          type="radio"
        />
        <label aria-label="2 stars" class="rating__label" for="rating3-2"
          ><i class="rating__icon rating__icon--star fa fa-star"></i
        ></label>
        <input
          class="rating__input"
          name="rating3"
          id="rating3-2"
          value="2"
          @click=${(evt: CustomEvent) => this.ratingChanged(2)}
          type="radio"
        />
        <label aria-label="3 stars" class="rating__label" for="rating3-3"
          ><i class="rating__icon rating__icon--star fa fa-star"></i
        ></label>
        <input
          class="rating__input"
          name="rating3"
          id="rating3-3"
          value="3"
          @click=${(evt: CustomEvent) => this.ratingChanged(3)}
          type="radio"
        />
        <label aria-label="4 stars" class="rating__label" for="rating3-4"
          ><i class="rating__icon rating__icon--star fa fa-star"></i
        ></label>
        <input
          class="rating__input"
          name="rating3"
          id="rating3-4"
          @click=${(evt: CustomEvent) => this.ratingChanged(4)}
          value="4"
          type="radio"
        />
        <label aria-label="5 stars" class="rating__label" for="rating3-5"
          ><i class="rating__icon rating__icon--star fa fa-star"></i
        ></label>
        <input
          class="rating__input"
          name="rating3"
          id="rating3-5"
          @click=${(evt: CustomEvent) => this.ratingChanged(5)}
          value="5"
          type="radio"
        />
      </div>
    </div>`;
  }

  ratingChanged(rating: number) {
    this.dispatchEvent(
      new CustomEvent(RatingInput.VALUE_CHANGED_EVENT, {
        bubbles: true,
        cancelable: false,
        detail: {
          value: rating,
        },
      })
    );
  }
}
