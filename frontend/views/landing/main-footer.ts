import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import '@vaadin/icon';
import '@vaadin/icons';
import {AnimationBase} from 'Frontend/view';
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import {Binder, field} from "@hilla/form";
import NewsletterSubscriber from "Frontend/generated/com/xor/holdall/data/model/contact/NewsletterSubscriber";
import NewsletterSubscriberModel from "Frontend/generated/com/xor/holdall/data/model/contact/NewsletterSubscriberModel";
import {ContactPageEndpoint, FooterDetailsEndpoint, ProductCategoryEndpoint} from "Frontend/generated/endpoints";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import ProductCategory from "Frontend/generated/com/xor/holdall/data/model/product/masters/ProductCategory";
import {translate} from "lit-translate";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import FooterDetails from "Frontend/generated/com/xor/holdall/data/model/footer/FooterDetails";
import {languageStore} from "Frontend/stores/language-store";

@customElement('main-footer')
export class MainFooter extends AnimationBase {

    private binder = new Binder<NewsletterSubscriber, NewsletterSubscriberModel>(this, NewsletterSubscriberModel);

    @state()
    private featuredCats: ProductCategory[] = [];

    @state()
    private footerDetails: FooterDetails | undefined = undefined;

    render() {
        // let isXSScreen = false;
        // let isSmallScreen = false;
        // if (window.screen) {
        //     isXSScreen = window.screen.availWidth < 500;
        //     isSmallScreen = window.screen.availWidth < 1025;
        // }

        return html`
            <footer class="text-primary-contrast">
                <div class="footer-inner-top flex flex-col-xs justify-between flex-1 gap-m footer-padding">
                    <div class="flex flex-1 items-center">
                        <h2 class="text-40 leading-s max-w-60p">${translate("footer.sign-up-text")}</h2>
                    </div>
                    <div class="flex-1 items-start justify-center flex pr-xl">
                        <div class="flex flex-1 gap-s">
                            <vaadin-email-field class="flex-1" theme="footer-mail-field"
                                                placeholder="Email"
                                                error-message="Pleas enter valid email id"
                                                ${field(this.binder.model.mailId)}
                            ></vaadin-email-field>
                            <vaadin-button theme="outlined rounded primary footer-button" @click="${() => {
                                this.subNewsletter().then();
                            }}">${translate("global.sign-up")}
                            </vaadin-button>
                        </div>
                    </div>
                </div>

                <div class="footer-inner footer-padding">
                    <div class="flex flex-col-xs gap-s justify-between text-primary-contrast">
                        <div class="flex flex-col flex-1 gap-m">
                            <div class="flex flex-col gap-l">
                                <img id="footer-logo" src="/icons/logo-footer-white.png" alt="">
                            </div>
                            <div>
                                <span>
                                    ${this.footerDetails ? CommonUIUtils.getStringSafeCurrentLang(this.footerDetails.descriptionText, this.footerDetails.descriptionTextVn) : ''}
                                </span>
                            </div>
                            <div class="flex flex-col justify-start flex-1 gap-m">
                                <span>A. ${this.footerDetails ? CommonUIUtils.getStringSafeCurrentLang(this.footerDetails.address, this.footerDetails.addressVn) : ''}</span>
                                <span>E. ${this.footerDetails ? this.footerDetails.email : ''}</span>
                                <span>T. ${this.footerDetails ? this.footerDetails.tel : ''}</span>
                                <span>Mon - Sat 8:00 AM - 5:00 PM</span>
                                <ul class="list-none flex gap-l p-0">
                                    <li>
                                        <a target="_blank" href="${this.footerDetails ? CommonUIUtils.getStringSafe(this.footerDetails.socialLinkIG, "/") : '/'}">
                                            <img class="footer-social-icon" src="/icons/social/instagram.png"
                                                 alt="Instagram">
                                        </a>
                                    </li>
                                    <li>
                                        <a target="_blank" href="${this.footerDetails ? CommonUIUtils.getStringSafe(this.footerDetails.socialLinkFB, "/") : '/'}">
                                            <img class="footer-social-icon" src="/icons/social/facebook.png"
                                                 alt="Facebook">
                                        </a>
                                    </li>
                                    <li>
                                        <a target="_blank" href="${this.footerDetails ? CommonUIUtils.getStringSafe(this.footerDetails.socialLinkYT, "/") : '/'}">
                                            <img class="footer-social-icon" src="/icons/social/youtube_icon.png"
                                                 alt="Youtube">
                                        </a>
                                    </li>
                                    <li>
                                        <a target="_blank" href="${this.footerDetails ? CommonUIUtils.getStringSafe(this.footerDetails.socialLinkTikTok, "/") : '/'}">
                                            <img class="footer-social-icon" src="/icons/social/Tiktok.png"
                                                 alt="TikTok">
                                        </a>
                                    </li>
                                    <li>
                                        <a target="_blank" href="${this.footerDetails ? CommonUIUtils.getStringSafe(this.footerDetails.socialLinkLinkedIn, "/") : '/'}">
                                            <img class="footer-social-icon" src="/icons/social/Linkedin.png"
                                                 alt="LinkedIn">
                                        </a>
                                    </li>
                                </ul>
                            </div>
                        </div>
                        <div class="flex flex-col justify-start flex-1 pl-xl pl-0-xs text-primary-contrast mt-120">
                            <ul class="list-none p-0 m-0 flex flex-col gap-m">
                                <li><span class="footer-header text-primary-contrast"
                                          style="font-size: 20px">${translate("global.categories")}</span></li>
                                ${this.featuredCats.map(category => {
                                    return html`
                                        <li><a class="text-primary-contrast"
                                               href="/shop/${category.id}">${CommonUIUtils.getStringSafeCurrentLang(category.category, category.categoryVN)}</a>
                                        </li>`;
                                })}
                            </ul>
                        </div>
                        <div class="flex flex-col justify-start flex-1 pl-xl pl-0-xs text-primary-contrast  mt-120">
                            <ul class="list-none p-0 m-0 flex flex-col gap-m">
                                <li><span class="footer-header text-primary-contrast"
                                          style="font-size: 20px">${translate("global.company")}</span></li>
                                <li><a class="text-primary-contrast" href="/about-us">${translate("menus.about-us")}</a>
                                </li>
                                <li><a class="text-primary-contrast" href="/blogs">${translate("menus.blog")}</a></li>
                                <li><a class="text-primary-contrast"
                                       href="/contact">${translate("global.contact-us")}</a></li>
                                <li><a class="text-primary-contrast"
                                       href="/account-registration">${translate("menus.membership")}</a></li>
                                <li><a class="text-primary-contrast"
                                       href="/terms-and-conditions">${translate("menus.terms-conditions")}</a>
                                </li>
                                <li><a class="text-primary-contrast"
                                       href="/privacy-policy">${translate("menus.privacy-policy")}</a></li>
                            </ul>
                        </div>
                        <div class="flex flex-col justify-start flex-1 pl-xl pl-0-xs text-primary-contrast mt-120 ">
                            <ul class="list-none p-0 m-0 mt-s flex flex-col gap-m pb-xl">
                                <li><span class="footer-header text-primary-contrast"
                                          style="font-size: 20px">${translate("global.more-info")}</span></li>
                                <li><a class="text-primary-contrast"
                                       href="/shipping-policy">${translate("menus.shipping-info")}</a></li>
                                <li><a class="text-primary-contrast"
                                       href="/warranty-policy">${translate("menus.warranty-policy")}</a>
                                </li>
                                <li><a class="text-primary-contrast"
                                       href="/payment-policy">${translate("menus.payment-policy")}</a></li>
                                <li><a class="text-primary-contrast"
                                       href="/terms-and-conditions">${translate("menus.terms-conditions")}</a>
                                </li>
                            </ul>
                        </div>
                    </div>
                    <div class="flex justify-between border-t border-color-white mt-xl">
                        <div class="flex flex-col pt-m items-center justify-center pb-l">
                            <div>${this.footerDetails ? this.footerDetails.copyrightNotice : ''}</div>
                        </div>
                        <div class="flex items-center justify-end">
                            <ul class="list-none flex gap-s p-0">
                                <li><img class="w-s" src="/icons/pm_visa.png" alt="VISA"></li>
                                <li><img class="w-s" src="/icons/pm_master_card.png" alt="Master Card"></li>
                                <li><img class="w-s" src="/icons/pm_paypal.png" alt="PayPal"></li>
                                <li><img class="w-s" src="/icons/pm_apple_pay.png" alt="ApplePay"></li>
                                <li><img class="w-s" src="/icons/pm_discover.png" alt="Discover"></li>
                            </ul>
                        </div>

                    </div>
                </div>
            </footer>`;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.featuredCats = await ProductCategoryEndpoint.getFeaturedCategories();
        this.footerDetails = await FooterDetailsEndpoint.getFooterDetails();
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