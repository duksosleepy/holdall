import '@vaadin/button';
import '@vaadin/email-field';
import {RecaptchaEndpoint, UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {load, ReCaptchaInstance} from 'recaptcha-v3';

@customElement('password-recovery-view')
export class PasswordRecoveryView extends View {
  @state()
  showEmailError = false;

  @query('#captcha-container')
  _captchaContainer: any;

  @state()
  private captchaInput = '';

  @state()
  private captchaError = false;

  @query('#email-field')
  emailField: any;

  @query('#captcha-field')
  captchaField: any;

  private code: String = '';
  private generatedPrimCaptcha = false;

  enteredEmail = '';

  recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;

  render() {
    return html`
      <div class="w-full bg-contrast-90 text-primary-contrast">
        <div class="container">
          <div class="w-full p-l">
            <h1 class="m-0 text-primary-contrast">Password Recovery</h1>
          </div>
        </div>
      </div>
      <div class="w-full p-l">
        <div class="container items-center">
          <div class="bg-primary-10 p-l text-primary border rounded-l border-primary-50 mb-m">
            <h4 class="text-primary">Enter your register email address below and click submit</h4>
            <p>You will receive an email with password recovery instructions</p>
          </div>
          <div class="flex flex-col gap-l pt-l pb-l" style="width: 80%">
            <vaadin-email-field
              id="email-field"
              class="flex-1"
              label="Enter Registered Email address"
              placeholder="Enter Registered Email address"
              error-message="Please enter a valid email address"
              clear-button-visible
              @value-changed=${(evt: CustomEvent) => {
                this.enteredEmail = evt.detail.value;
              }}
            ></vaadin-email-field>
            <div class="captcha">
              <div id="captcha-container" class="captcha-container"></div>
              <vaadin-button theme="small tertiary" @click="${this.refreshCaptcha}">Refresh Captcha</vaadin-button>
            </div>
            <vaadin-text-field
              id="captcha-field"
              label="Enter Captcha"
              @value-changed="${this.captchaChanged}"
              required
              colspan="2"
            ></vaadin-text-field>

            <div class="${this.showEmailError ? '' : 'hidden'} bg-error-10 p-l text-error rounded-l">
              <span>Entered email dose not exist!</span>
            </div>
            <div class="${this.captchaError ? '' : 'hidden'} bg-error-10 p-l text-error rounded-l">
              <span>Incorrect Captcha</span>
            </div>

            <vaadin-button
              theme="primary"
              @click=${(evt: CustomEvent) => {
                this.processPasswordRecoveryRequest();
              }}
              >Submit</vaadin-button
            >
          </div>
        </div>
      </div>
    `;
  }

  captchaChanged = (e: CustomEvent) => {
    this.captchaInput = e.detail.value;
  };

  async refreshCaptcha(_event: CustomEvent) {
    this.createCaptcha();
  }

  createCaptcha() {
    if (!this._captchaContainer) {
      return;
    }

    this._captchaContainer.innerHTML = '';

    var charsArray = 'abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ';
    var numbersArray = '0123456789';
    var lengthOtp = 6;
    var captcha = [];
    for (var i = 0; i < lengthOtp; i++) {
      //below code will not allow Repetition of Characters
      if (i % 2 == 0) {
        var index = Math.floor(Math.random() * charsArray.length + 1); //get the next character from the array
        if (captcha.indexOf(charsArray[index]) == -1) captcha.push(charsArray[index]);
        else i--;
      } else {
        var index = Math.floor(Math.random() * numbersArray.length + 1); //get the next character from the array
        if (captcha.indexOf(numbersArray[index]) == -1) captcha.push(numbersArray[index]);
        else i--;
      }
    }
    var canv = document.createElement('canvas') as HTMLCanvasElement;
    canv.id = 'captcha';
    canv.width = 100;
    canv.height = 50;
    let ctx = canv.getContext('2d');
    ctx!.font = '25px Georgia';
    ctx!.strokeText(captcha.join(''), 0, 30);
    //storing captcha so that can validate you can save it somewhere else according to your specific requirements
    this.code = captcha.join('');
    this._captchaContainer.appendChild(canv); // adds the canvas to the body element
  }

  updated() {
    if (!this.generatedPrimCaptcha) {
      this.createCaptcha();
      this.generatedPrimCaptcha = true;
    }
  }

  async processPasswordRecoveryRequest() {
    const token = await this.recaptcha.execute('submit');
    var valid = await RecaptchaEndpoint.validateToken(token);
    if (!valid.result) {
      AppNotification.showError('Captcha validation failed, Please try again');
      return;
    }

    if (!(this.captchaInput && this.captchaInput.length > 0)) {
      this.captchaError = true;
      this.createCaptcha();
      return;
    } else {
      this.captchaError = false;
    }

    if (!this.validateCaptcha()) {
      this.captchaError = true;
      this.createCaptcha();
      return;
    } else {
      this.captchaError = false;
    }

    if (!this.enteredEmail || this.enteredEmail.length <= 4) {
      AppNotification.showError('Please enter valid email address');
      return;
    }

    var registered = await UserInfoEndpoint.isEmailRegistered(this.enteredEmail);
    if (!registered) {
      this.showEmailError = true;
      return;
    }

    var result = await UserInfoEndpoint.sendPasswordRecoveryMail(this.enteredEmail);
    if (result) {
      AppNotification.showSuccess('Password recovery succesfully sent to your email id');
      this.clearForm();
    }
  }

  clearForm() {
    if (this.captchaField) {
      (this.captchaField as HTMLInputElement).value = '';
    }
    if (this.emailField) {
      (this.emailField as HTMLInputElement).value = '';
    }
    this.createCaptcha();
  }

  validateCaptcha() {
    return this.captchaInput == this.code;
  }

  async connectedCallback() {
    super.connectedCallback();
    var siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
    this.recaptcha = await load(siteKey);
  }
}
