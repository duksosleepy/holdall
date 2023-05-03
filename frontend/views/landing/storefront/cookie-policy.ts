import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import "../components/bread-crumb-component";

@customElement('cookie-policy')
export class CookiePolicy extends AnimationBase {
  render() {
    return html`
      <bread-crumb-component .crumbText="${'Blog'}"></bread-crumb-component>

      <div class="container">
        <div class="pt-xl pb-xl"></div>
      </div>`;
  }
}
