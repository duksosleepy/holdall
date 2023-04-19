import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import '@vaadin/icon';
import '@vaadin/icons';
import {AnimationBase} from 'Frontend/view';

@customElement('main-footer')
export class MainFooter extends AnimationBase {
    render() {
        return html`
            <footer class="p-s mt-l">
                <div class="container text-primary-contrast p-m flex">
                    <div class="flex flex-col flex-1">
                        <ul class="list-none">
                            <li><a class="text-primary-contrast" href="/about-us">About Us</a></li>
                            <li><a class="text-primary-contrast" href="/terms-and-conditions">Terms & Conditions</a>
                            </li>
                            <li><a class="text-primary-contrast" href="/disclaimer">Disclaimer</a></li>
                        </ul>
                    </div>
                    <div class="flex flex-col flex-1">
                        <ul class="list-none">
                            <li><a class="text-primary-contrast" href="/eula">EULA</a></li>
                            <li><a class="text-primary-contrast" href="/privacy-policy">Privacy Policy</a></li>
                            <!-- <li><a class="text-primary-contrast" href="/return-policy">Return & Refund Policy</a></li> -->
                        </ul>
                    </div>
                    <div class="flex-1">
                        <ul class="list-none">
                            <li><a class="text-primary-contrast" href="/contact-us">Contact Us</a></li>
                            <li><a class="text-primary-contrast" href="/faqs">FAQ</a></li>
                        </ul>
                    </div>
                    <div></div>
                </div>
                <div class="container">
                    <div class="text-center text-primary-contrast p-m">© Copyright 2023. All Rights Reserved.</div>
                </div>
            </footer>`;
    }
}