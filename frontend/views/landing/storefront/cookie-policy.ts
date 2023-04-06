import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';

@customElement('cookie-policy')
export class CookiePolicy extends AnimationBase {
  render() {
    return html`<div class="w-full bg-contrast-90 text-primary-contrast">
        <div class="container">
          <div class="w-full p-l">
            <h1 class="m-0 text-primary-contrast">About Us</h1>
          </div>
        </div>
      </div>
      <div class="container">
        <div class="pt-xl pb-xl"></div>
      </div>`;
  }
}
