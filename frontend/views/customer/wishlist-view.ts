import {customElement} from "lit/decorators";
import {View} from "Frontend/view";
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from "@vaadin/router";
import {state} from "lit/decorators.js";
import CustomerWishList from "Frontend/generated/com/xor/holdall/data/model/user/customer/cart/CustomerWishList";
import {isLoggedIn} from "Frontend/login/auth";
import {html} from "lit";
import "../landing/components/bread-crumb-component";
import "./components/wish-list-item";
import {CustomerWishListEndpoint} from "Frontend/generated/endpoints";

@customElement('wishlist-view')
export class WishlistView extends View implements BeforeEnterObserver {

    @state()
    loadingData = true;

    customerWishList: CustomerWishList | undefined = undefined;

    render() {
        if (!isLoggedIn() || !this.customerWishList) {
            return '';
        }

        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }


        if (this.customerWishList.items.length <= 0) {
            return html`
                <bread-crumb-component .crumbText="${'Wishlist'}"></bread-crumb-component>
                <div class="container">
                    <div class="mt-xl mb-xl py-xl">
                        <div class="container">
                            <div class="p-xl border border-contrast-30 rounded-m">
                                <h1>There are no products in your wish list.</h1>
                                <span class="text-l">Check out our <a href="/shop">shop</a> and add products yo your
                                    wishlist!</span>
                            </div>
                        </div>
                    </div>
                </div>`;
        }

        return html`
            <bread-crumb-component .crumbText="${'Wishlist'}"></bread-crumb-component>
            <div class="container">
                <div class="mt-m p-l mb-xl flex flex-col">
                    ${this.customerWishList.items.map(item => {
                        if (!item) {
                            return '';
                        }

                        return html`
                            <wish-list-item .productId="${item.id}"
                                            @on-item-removed-from-wishlist=${(evt: CustomEvent) => {
                                                this.loadWishlist().then();
                                            }}></wish-list-item>`;
                    })}
                </div>
            </div>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        await this.loadWishlist();
    }

    async loadWishlist() {
        this.loadingData = true;
        this.customerWishList = await CustomerWishListEndpoint.getCurrentUserWishList();
        this.loadingData = false;
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        if (!isLoggedIn()) {
            Router.go("/login-register");
        }
    }
}
