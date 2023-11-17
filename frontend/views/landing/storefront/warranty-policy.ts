import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import "../components/bread-crumb-component";

@customElement('warranty-policy')
export class WarrantyPolicy extends AnimationBase {
    render() {
        return html`
            <bread-crumb-component .crumbText="${'Warranty Policy'}"></bread-crumb-component>
            <div class="container">
                <div class="mb-xxl">
                    <div>
                        <div align="center" class="MsoNormal" style="text-align:center;line-height:115%;"><a
                                name="_2cipo4yr3w5d"></a>
                            <div align="center" class="MsoNormal" style="text-align: left; line-height: 150%;">
                                <strong><span style="font-size: 26px;"><span
                                        data-custom-class="title">RETURN POLICY</span></span></strong></div>
                            <div align="center" class="MsoNormal" style="text-align: left; line-height: 150%;"><br>
                            </div>
                            <div align="center" class="MsoNormal" style="text-align: left; line-height: 150%;"><span
                                    style="font-size: 15px;"><span style="color: rgb(89, 89, 89);"><strong><span
                                    data-custom-class="subtitle">Last updated <bdt
                                    class="question">November 17, 2023</bdt></span></strong></span></span></div>
                            <div align="center" class="MsoNormal" style="text-align: left; line-height: 150%;"><br>
                            </div>
                            <div align="center" class="MsoNormal" style="text-align: left; line-height: 150%;"><span
                                    style="font-size: 15px;"><br><a name="_2cipo4yr3w5d"></a></span></div>
                        </div>
                        <div class="MsoNormal" data-custom-class="body_text" style="line-height: 1.5;"><span
                                style="font-size: 15px; line-height: 115%; font-family: Arial; color: rgb(89, 89, 89);"><bdt
                                class="block-component"></bdt></span></div>
                        <div data-custom-class="heading_1"><strong><span
                                style="font-size: 19px;">REFUNDS</span></strong></div>
                        <div style="line-height: 1.5;"><br></div>
                        <div data-custom-class="body_text" style="line-height: 1.5;"><span style="font-size: 15px;">All sales are final and no refund will be issued.<bdt
                                class="block-component"></bdt></span></div>
                        <div style="line-height: 1.5;"><br></div>
                        <div data-custom-class="heading_1" style="line-height: 1.5;"><span
                                style="font-size: 19px; color: rgb(0, 0, 0);"><strong>QUESTIONS</strong></span></div>
                        <div style="line-height: 1.5;"><br></div>
                        <div data-custom-class="body_text" style="line-height: 1.5;"><span
                                style="font-size: 15px; color: rgb(89, 89, 89);">If you have any questions concerning our return policy, please contact us at:</span>
                        </div>
                        <div data-custom-class="body_text" style="line-height: 1.1;"><br></div>
                        <div data-custom-class="body_text" style="line-height: 1.5;"><span style="font-size: 15px;"><bdt
                                class="block-component"></bdt></span></div>
                        <div data-custom-class="body_text" style="line-height: 1.5;"><span style="font-size: 15px;"><bdt
                                class="question"><span
                                style="color: rgb(89, 89, 89);">+84 1335 334 635</span></bdt><span
                                style="color: rgb(89, 89, 89);"><bdt
                                class="statement-end-if-in-editor"></bdt></span></span></div>
                        <div data-custom-class="body_text" style="line-height: 1.5;"><span
                                style="font-size: 15px; color: rgb(89, 89, 89);"><bdt class="question">support@holdall.com</bdt></span>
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