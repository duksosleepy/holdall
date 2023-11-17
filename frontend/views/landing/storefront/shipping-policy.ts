import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import "../components/bread-crumb-component";

@customElement('shipping-policy')
export class ShippingPolicy extends AnimationBase {
  render() {
    return html`
        <bread-crumb-component .crumbText="${'Shipping Policy'}"></bread-crumb-component>

        <div class="container">
            <div class="pt-xl pb-xl">
                <div>
                    <div><strong><span style="font-size: 26px;"><span data-custom-class="title">SHIPPING &amp; DELIVERY POLICY</span></span></strong>
                    </div>
                    <div><br></div>
                    <div><span style="color: rgb(127, 127, 127);"><strong><span style="font-size: 15px;"><span
                            data-custom-class="subtitle">Last updated <bdt
                            class="question">November 17, 2023</bdt></span></span></strong></span></div>
                    <div><br></div>
                    <div><br></div>
                    <div><br></div>
                    <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                            style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text"><bdt
                            class="block-component"></bdt></span></span></span></div>
                    <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                            style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text">Please carefully review our Shipping &amp; Delivery Policy when purchasing our products. This policy will apply to any order you place with us.</span></span></span>
                    </div>
                    <div style="line-height: 1.5;"><br></div>
                    <div style="line-height: 1.5;"><span data-custom-class="heading_1"><strong><span
                            style="color: rgb(127, 127, 127);"><span
                            style="color: rgb(89, 89, 89); font-size: 15px;"><span
                            data-custom-class="heading_1"><strong>WHAT ARE MY SHIPPING &amp; DELIVERY OPTIONS?</strong></span></span></span></strong></span><span
                            style="color: rgb(127, 127, 127);"><span
                            style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text"><bdt
                            class="block-component"></bdt></span></span></span></div>
                    <div style="line-height: 1.5;"><br></div>
                    <div style="line-height: 1.5;"><strong><span
                            data-custom-class="heading_2">In-Store Pickup</span></strong></div>
                    <div style="line-height: 1.5;"><br></div>
                    <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                            style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text"><bdt
                            class="block-component"></bdt>In-store<bdt
                            class="block-component"></bdt></span></span></span> <span
                            style="color: rgb(127, 127, 127);"><span
                            style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text">pickup is available for <bdt
                            class="question">All Purchases</bdt>.&nbsp;</span><span data-custom-class="body_text">Pickups are available&nbsp;</span></span></span>
                        <bdt class="question"><span data-custom-class="body_text">__________</span></bdt>
                        .
                        <bdt class="statement-end-if-in-editor">
                            <bdt class="block-component"></bdt>
                        </bdt>
                        <span data-custom-class="body_text"><bdt class="statement-end-if-in-editor"><span
                                data-custom-class="body_text"><bdt class="block-component"></bdt></span></bdt></span>
                    </div>
                    <div style="line-height: 1.5;"><br></div>
                    <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                            style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text">We offer various shipping options. In some cases a third-party supplier may be managing our inventory and will be responsible for shipping your products.<span
                            style="color: rgb(127, 127, 127);"><span
                            style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text"><span
                            style="color: rgb(127, 127, 127);"><span
                            style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text"><bdt
                            class="statement-end-if-in-editor"><span data-custom-class="body_text"></span></bdt></span></span></span></span></span></span></span><span
                            data-custom-class="body_text"><bdt class="block-component"></bdt></span></span></span>
                        <bdt class="block-component"></bdt>
                    </div>
                    <div style="line-height: 1.5;"><br></div>
                    <div style="line-height: 1.5;"><strong><span data-custom-class="heading_2"><bdt
                            class="block-component"></bdt>Shipping Fees</span></strong></div>
                    <div style="line-height: 1.5;"><br></div>
                    <div>
                        <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                                style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text">We <bdt
                                class="block-component"></bdt>offer <bdt class="block-component"></bdt>shipping at the following rates:</span><span
                                data-custom-class="body_text"><bdt
                                class="block-component"></bdt></span></span></span><br><br></div>
                    </div>
                    <div>
                        <table style="width: 42%; margin-right: calc(58%);">
                            <tbody>
                            <tr>
                                <td style="width: 46.518%; border-bottom: 1px solid black;">
                                    <div style="text-align: center; line-height: 1.4;"><br></div>
                                </td>
                                <td style="width: 53.7492%; text-align: center; line-height: 1.4; border-bottom: 1px solid black;">
                                    <span style="color: rgb(127, 127, 127);"><span
                                            style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                            data-custom-class="body_text"><strong><bdt
                                            class="question">Standard</bdt></strong></span></span></span>
                                    <bdt class="block-component"></bdt>
                                    <br><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><bdt class="question"><strong>7-10</strong></bdt></span></span></span>
                                    <bdt class="statement-end-if-in-editor"></bdt>
                                </td>
                            </tr>
                            </tbody>
                        </table>
                    </div>
                    <div>
                        <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                                style="color: rgb(89, 89, 89); font-size: 15px;"><span data-custom-class="body_text"><bdt
                                class="forloop-component"></bdt></span></span></span></div>
                        <div>
                            <table style="width: 42%; margin-right: calc(58%);">
                                <tbody>
                                <tr>
                                    <td style="width: 46.3069%; text-align: center; line-height: 1.4;"><span
                                            style="color: rgb(127, 127, 127);"><span
                                            style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                            data-custom-class="body_text"><bdt class="question">__________</bdt></span></span></span>
                                    </td>
                                    <td style="width: 53.9603%; text-align: center; line-height: 1.4;"><span
                                            style="color: rgb(127, 127, 127);"><span
                                            style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                            data-custom-class="body_text"><bdt class="question">__________</bdt></span></span></span>
                                    </td>
                                </tr>
                                </tbody>
                            </table>
                            <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                                    style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                    data-custom-class="body_text"><bdt class="forloop-component"></bdt></span><span
                                    data-custom-class="body_text"><bdt class="statement-end-if-in-editor"><bdt
                                    class="block-component"></bdt></bdt></span><span data-custom-class="body_text"><bdt
                                    class="statement-end-if-in-editor"><bdt class="block-component"></bdt></bdt></span></span></span>
                            </div>
                            <div style="line-height: 1.5;"><br></div>
                            <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                                    style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                    data-custom-class="body_text">All times and dates given for delivery of the products are given in good faith but are estimates only.<bdt
                                    class="block-component"></bdt><span style="color: rgb(127, 127, 127);"><span
                                    style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                    data-custom-class="body_text"><bdt class="statement-end-if-in-editor"><bdt
                                    class="statement-end-if-in-editor"></bdt></bdt></span></span></span></span><span
                                    data-custom-class="body_text"><bdt class="block-component"><bdt
                                    class="block-component"></bdt></bdt></span></span></span></div>
                            <div style="line-height: 1.5;"><br></div>
                            <div>
                                <div>
                                    <div>
                                        <div>
                                            <div>
                                                <div>
                                                    <div>
                                                        <div style="line-height: 1.5;"><span
                                                                style="color: rgb(127, 127, 127);"><span
                                                                style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                                                data-custom-class="heading_1"><strong>DO YOU DELIVER INTERNATIONALLY?</strong></span><span
                                                                data-custom-class="body_text"><bdt
                                                                class="statement-end-if-in-editor"><bdt
                                                                class="statement-end-if-in-editor"><bdt
                                                                class="statement-end-if-in-editor"><span
                                                                style="color: rgb(127, 127, 127);"><span
                                                                style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                                                data-custom-class="body_text"><bdt
                                                                class="block-component"></bdt></span></span></span></bdt></bdt></bdt></span></span></span>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </div>
                            <div>
                                <div style="line-height: 1.5;"><br></div>
                                <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text">We do not offer international shipping.</span><span
                                        data-custom-class="body_text"><bdt class="statement-end-if-in-editor"><bdt
                                        class="block-component"><bdt class="block-component"></bdt><bdt
                                        class="block-component"></bdt></bdt></bdt></span><span
                                        data-custom-class="heading_1"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><bdt class="statement-end-if-in-editor"><bdt
                                        class="statement-end-if-in-editor"><bdt class="statement-end-if-in-editor"><bdt
                                        class="block-component"><bdt
                                        class="block-component"></bdt></bdt></bdt></bdt></bdt></span></span></span></span></span></span>
                                </div>
                                <div style="line-height: 1.5;"><br></div>
                                <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="heading_1"><strong>HOW CAN YOU CONTACT US ABOUT THIS POLICY?</strong></span></span></span>
                                </div>
                                <div style="line-height: 1.5;"><br></div>
                                <div style="line-height: 1.5;"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text">If you have any further questions or comments, you may contact us by:</span><span
                                        data-custom-class="heading_1"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="heading_1"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><bdt class="block-component"></bdt></span></span></span></span></span></span></span></span></span><span
                                        data-custom-class="heading_1"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="heading_1"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><bdt class="block-component"></bdt></span></span></span></span></span></span></span><span
                                        data-custom-class="body_text"><bdt class="statement-end-if-in-editor"><bdt
                                        class="block-component"></bdt></bdt></span></div>
                                <ul>
                                    <li><span style="font-size: 15px; color: rgb(89, 89, 89);"><span
                                            style="font-size: 15px; color: rgb(89, 89, 89);"><span
                                            data-custom-class="body_text">Email: <bdt class="question">support@holdall.com</bdt></span></span></span>
                                    </li>
                                </ul>
                                <div><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><bdt class="statement-end-if-in-editor"><span
                                        style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><bdt class="block-component"><span
                                        style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><bdt class="statement-end-if-in-editor"><bdt
                                        class="statement-end-if-in-editor"><bdt
                                        class="statement-end-if-in-editor"></bdt></bdt></bdt></span></span></span></bdt></span></span></span></span></span></span></span></span></span></bdt></span></span></span></span><span
                                        data-custom-class="body_text"><span style="color: rgb(127, 127, 127);"><span
                                        style="color: rgb(89, 89, 89); font-size: 15px;"><span
                                        data-custom-class="body_text"><bdt class="statement-end-if-in-editor"><bdt
                                        class="statement-end-if-in-editor"><bdt
                                        class="block-component"></bdt></bdt></bdt></span></span></span></span></span></span>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>`;
  }

  connectedCallback() {
    super.connectedCallback();
    this.scrollToTop();
  }

}
