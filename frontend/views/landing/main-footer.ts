import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import '@vaadin/icon';
import '@vaadin/icons';
import {AnimationBase} from 'Frontend/view';
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {Binder, field} from "@hilla/form";
import NewsletterSubscriber from "Frontend/generated/com/xor/holdall/data/model/contact/NewsletterSubscriber";
import NewsletterSubscriberModel from "Frontend/generated/com/xor/holdall/data/model/contact/NewsletterSubscriberModel";
import {ContactPageEndpoint} from "Frontend/generated/endpoints";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";

@customElement('main-footer')
export class MainFooter extends AnimationBase {

    private binder = new Binder<NewsletterSubscriber, NewsletterSubscriberModel>(this, NewsletterSubscriberModel);

    render() {
        return html`
            <footer class="pt-xl px-m pb-s border-t border-contrast-30">
                <div class="container text-body p-m flex gap-s justify-between">
                    <div class="flex flex-col items-center flex-1">
                        <div class="flex flex-col gap-l">
                            <img style="max-width: 150px" src="/icons/logo.png" alt="">
                        </div>
                    </div>
                    <div class="flex flex-col justify-start flex-1 pl-xl">
                        <h5 class="mb-s">Address</h5>
                        <span>Công Ty TNHH Sáng Tâm, MST: 0306131754 do sở KHĐT TPHCM cấp ngày 8/04/2022,</span>
                        <span>Đc: 32-34 Đường 74 phường 10 quận 6 TPHCM</span>
                    </div>
                    <div class="flex flex-col justify-start flex-1 pl-xl">
                        <h5>Quick Links</h5>
                        <ul class="list-none p-0 mt-s">
                            <li><a class="text-body" href="/about-us">About Us</a></li>
                            <li><a class="text-body" href="/terms-and-conditions">Terms & Conditions</a>
                            </li>
                            <li><a class="text-body" href="/disclaimer">Disclaimer</a></li>
                            <li><a class="text-body" href="/eula">EULA</a></li>
                            <li><a class="text-body" href="/privacy-policy">Privacy Policy</a></li>
                        </ul>
                    </div>
                    <div class="flex flex-col justify-start flex-1">
                        <h5>Contact</h5>
                        <ul class="list-none p-0 mt-s mb-l">
                            <li><a class="text-body" href="/contact">Contact HoldAll</a></li>
                            <li><a class="text-body" href="/faqs">FAQ</a></li>
                        </ul>

                        <h5>Email Address</h5>
                        <a class="text-body" href="mailto:dnhutnhut@gmail.com">dnhutnhut@gmail.com</a>

                    </div>
                    <div class="flex flex-col justify-start flex-1 gap-m">
                        <h5>Subscribe for updates</h5>
                        <div class="flex flex-col gap-s">
                            <vaadin-email-field error-message="Pleas enter valid email id"
                                                ${field(this.binder.model.mailId)}
                            ></vaadin-email-field>
                            <vaadin-button theme="primary" class="bg-blue" @click="${() => {
                                this.subNewsletter().then();
                            }}">Subscribe
                            </vaadin-button>
                            <div class="mt-m flex gap-m items-center justify-end">
                                <span class="fa-brands fa-cc-mastercard text-xxl text-blue" style="font-size: 2rem;"></span>
                                <span class="fa-brands fa-cc-visa text-xxl text-blue" style="font-size: 2rem;"></span>
                                <span class="fa-brands fa-cc-paypal text-xxl text-blue" style="font-size: 2rem;"></span>
                                <span class="fa-brands fa-cc-stripe text-xxl text-blue" style="font-size: 2rem;"></span>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="container flex flex-col">
                    
                    <div class="border-t border-contrast-30 mt-xl"></div>
                    <div class="flex flex-col pt-m items-center justify-center pb-l">
                        <div class="text-body">© Copyright 2023. All Rights Reserved.</div>
                    </div>
                </div>
            </footer>`;
    }

    async subNewsletter() {
        let valid = await this.binder.validate();
        if (valid.length > 0) {
            AppNotification.showError("Please enter email ID");
        }

        let subData = this.binder.value;
        subData.unSubscribed = false;
        subData.approvalStatus = ApprovalStatus.APPROVED;

        let result = await ContactPageEndpoint.subscribeNewsLetter(subData);
        if (result?.result) {
            AppNotification.showSuccess("Than you for subscribing for News Letter, We will send you updates on registered email address");
            this.binder.clear();
        } else {
            AppNotification.showError(result?.message!);
        }
    }
}