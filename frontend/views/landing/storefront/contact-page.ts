import '@vaadin/button';
import '@vaadin/dialog';
import '@vaadin/icon';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset';
import '@vaadin/text-field';
import '@vaadin/email-field';
import '@vaadin/number-field';
import '@vaadin/text-area';
import '@vaadin/form-layout';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {Binder, field} from '@hilla/form';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {ContactPageEndpoint, RecaptchaEndpoint} from 'Frontend/generated/endpoints';
import {load, ReCaptchaInstance} from 'recaptcha-v3';
import "../components/bread-crumb-component";
import ContactFormDataModel from "Frontend/generated/com/xor/holdall/data/model/contact/ContactFormDataModel";
import ContactFormData from "Frontend/generated/com/xor/holdall/data/model/contact/ContactFormData";
import {translate} from "lit-translate";

@customElement('contact-page')
export class ContactPage extends AnimationBase {
    @state()
    private name = '';

    @state()
    private phoneNo = '';

    @state()
    private email = '';

    @state()
    private description = '';

    @state()
    private subject = '';

    @state()
    private processingData = false;

    private binder = new Binder<ContactFormData, ContactFormDataModel>(this, ContactFormDataModel);

    recaptcha: ReCaptchaInstance = {} as ReCaptchaInstance;

    constructor() {
        super();
        this.setupBinder();
    }

    setupBinder() {
        this.binder.for(this.binder.model.name).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.phone).addValidator({
            message: 'Please enter valid contact no (max 10 digits)',
            validate: async (value: string) => {
                var regex = /^\d+$/;
                const reg = new RegExp(regex);
                return value ? reg.test(value) && value.length == 10 : false;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.description).addValidator({
            message: 'Please enter description (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.subject).addValidator({
            message: 'Please enter subject (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        this.binder.for(this.binder.model.subject).addValidator({
            message: 'subject line should be less than 100 characters',
            validate: async (value: string) => {
                return value ? value.length < 100 : true;
            },
            impliesRequired: true,
        });
    }

    render() {
        return html`
            <div class="px-xl p-0-m" id="featured-categories-container-other">
                <img class="object-fit-cover w-full rounded-l main-banner" src="/images/page-headers/contact-header.jpg"
                     alt="Contact Us">

                <div class="p-xl p-0-xs flex flex-col justify-center items-center">
                    <div class="flex flex-col py-xl w-700 border-b border-contrast">
                        <h1 class="font-size-landing m-0-xs">${translate("contactPage.head")} ${translate("contactPage.subhead")}</h1>
                        <vaadin-form-layout>
                            <vaadin-text-field label="${translate("global.name")}" colSpan="2"
                                               ${field(this.binder.model.name)}></vaadin-text-field>
                            <vaadin-email-field label="Email" ${field(this.binder.model.email)}></vaadin-email-field>
                            <vaadin-number-field label="${translate("global.phone")}"
                                                 ${field(this.binder.model.phone)}></vaadin-number-field>
                            <vaadin-text-field label="${translate("contactPage.subject")}" colSpan="2"
                                               ${field(this.binder.model.subject)}></vaadin-text-field>
                            <vaadin-text-area
                                    style=" min-height: 150px;"
                                    label="${translate("contactPage.description")}"
                                    colSpan="2"
                                    ${field(this.binder.model.description)}
                            ></vaadin-text-area>
                        </vaadin-form-layout>
                        <div>
                            <vaadin-button class="mt-l" theme="primary primary-frontend large" @click=${() => this.sendContactRequest()}>
                                ${translate("global.send")}
                            </vaadin-button>
                        </div>
                    </div>

                    <div class="flex flex-col py-xl w-700">
                        <h1 class="text-xxxl">${translate("contactPage.contactInfo")}</h1>
                        <div class="flex justify-between flex-col-xs gap-m-xs">
                            <div class="flex flex-col gap-xl">
                                <div class="flex flex-col gap-m">
                                    <span class="text-xl font-bold">${translate("global.phone")}</span>
                                    <span>+84 1335 334 635</span>
                                </div>
                                <div class="flex flex-col gap-m">
                                    <span class="text-xl font-bold">${translate("membership.address")}</span>
                                    <span>268 4395 Benedum Drive, New York, NY, 90025</span>
                                </div>
                            </div>
                            <div class="flex flex-col gap-xl">
                                <div class="flex flex-col gap-m">
                                    <span class="text-xl font-bold">Email</span>
                                    <span>+84 1335 334 635</span>
                                </div>
                                <div class="flex flex-col gap-m">
                                    <span class="text-xl font-bold">${translate("membership.working-hours")}</span>
                                    <span>Mon - Sat 8:00 AM - 5:00 PM</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>`;
    }

    async sendContactRequest() {
        const valid = await this.binder.validate();
        if (valid.length > 0) {
            AppNotification.showError('Please correct errors', 4000);
            return;
        }

        if (this.processingData) {
            return;
        }

        this.processingData = true;
        const token = await this.recaptcha.execute('submit');
        var captchaValid = await RecaptchaEndpoint.validateToken(token);
        if (!captchaValid.result) {
            AppNotification.showError('Captcha validation failed, Please try again');
            this.processingData = false;
            return;
        }

        const contactData = this.binder.value;

        const saved = await ContactPageEndpoint.sendContactMail(contactData);
        if (saved) {
            AppNotification.showSuccess('Thank you for registering with us. User your username and password to login');
            this.processingData = false;
            this.clearForm();
        } else {
            AppNotification.showError('Please correct errors!!');
        }

        this.processingData = false;
    }

    private clearForm() {
        this.binder.clear();
    }

    async connectedCallback() {
        super.connectedCallback();
        let siteKey = await RecaptchaEndpoint.getCaptchaSiteKey();
        this.recaptcha = await load(siteKey);
        this.scrollToTop();
    }
}