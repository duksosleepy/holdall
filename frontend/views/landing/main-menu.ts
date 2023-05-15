import '@vaadin/dialog';
import '@vaadin/icon';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset.js';
import '@vaadin/icons';
import '@vaadin/login';
import '@vaadin/text-field';
import {Router} from '@vaadin/router';
import ProductCategory from 'Frontend/generated/com/xor/holdall/data/model/product/masters/ProductCategory';
import {ProductCategoryEndpoint, WarehouseEndpoint} from 'Frontend/generated/endpoints';
import {isLoggedIn, logout} from 'Frontend/login/auth';
import {appStore} from 'Frontend/stores/app-store';
import {customerCart} from 'Frontend/stores/customer-cart';
import {AppComponent} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {AppNotification} from "Frontend/utils/messages/show-notifications";
import "./search-wrapper";
import {SearchWrapper} from "Frontend/views/landing/search-wrapper";
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import {dialogRenderer} from "@vaadin/dialog/lit.js";
import Warehouse from "Frontend/generated/com/xor/holdall/data/model/warehouse/Warehouse";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {warehouseStore} from "Frontend/stores/warehouse-store";

@customElement('main-menu')
export class MainMenu extends AppComponent {
    @state()
    featuredCategories: ProductCategory[] = [];

    @state()
    menuCategories: ProductCategory[] = [];
    @query("#search-wrapper")
    searchWrapper: any;
    @state()
    showStoreSelectionPopUp = false;
    @state()
    warehouses: Warehouse[] = [];
    @state()
    private showSearch = false;
    @state()
    private showAllCategories = false;
    @state()
    private firstLoad = true;

    render() {
        let cartQuantity = 0;
        if (customerCart.userCart) {
            customerCart.userCart.forEach((cartItem) => {
                cartQuantity += +cartItem.quantity;
            });
        }

        let isXSScreen = false;
        if (window.screen) {
            isXSScreen = window.screen.availWidth < 500;
        }

        return html`
            <div class="border-b border-contrast-30 flex flex-col desktop-menu">
                <div class="flex h-s bg-blue justify-between items-center">
                    <ul class="list-none flex m-0 p-0 pl-xl hidden-s gap-s">
                        <li class="text-primary-contrast border-r border-white px-m">
                            <a class="text-primary-contrast" href="mailto:dnhutnhut@gmail.com">dnhutnhut@gmail.com</a>
                        </li>
                        ${warehouseStore.warehouseId ? html`
                            <li class="text-primary-contrast border-r border-white px-m cursor-pointer"
                                @click="${() => {
                                    this.showStoreSelectionPopUp = true;
                                }}">
                                Change Store
                            </li>` : html`
                            <li class="text-primary-contrast border-r border-white px-m  cursor-pointer"
                                @click="${() => {
                                    this.showStoreSelectionPopUp = true;
                                }}">
                                Select Store
                            </li>`}
                    </ul>

                    <ul class="list-none flex m-0 p-0 pr-xl">
                        ${isLoggedIn() ?
                                html`
                                    <li class="text-primary-contrast border-r border-white px-m">
                                        Welcome ${appStore.currentUser.firstName}
                                    </li>
                                    <li class="text-primary-contrast border-r border-white px-m">
                                        <a class="text-primary-contrast" href="/my-account">Your Account</a>
                                    </li>
                                    <li class="text-primary-contrast px-m">
                                        <a class="text-primary-contrast" href="/logout">Logout</a>
                                    </li>` :
                                html`
                                    <li class="border-r border-white text-primary-contrast px-m">
                                        <a class="text-primary-contrast" href="/login-register">Login</a>
                                    </li>
                                    <li class="text-primary-contrast px-m">
                                        <a class="text-primary-contrast" href="/account-registration">Register</a>
                                    </li>
                                `}
                    </ul>

                </div>
                <div class="flex items-center pb-0 pt-xs">
                    <div class="hidden-s flex-1 flex flex-col items-start pl-xl">
                        <ul class="list-none">
                            <li class="text-secondary text-l">24/7 customer support</li>
                            <li class="text-center">
                                <vaadin-icon icon="vaadin:headset" class="text-xs mr-xs text-primary"></vaadin-icon>
                                <span>1800-256548621</span>
                            </li>
                        </ul>
                    </div>
                    <div class="flex flex-1 justify-center logo-container">
                        <a href="/"><img id="logo" class="mr-s" src="/icons/logo-horizontal.png" alt=""/></a>
                    </div>
                    <div class="cart-container flex-1 pr-xl">
                        <ul class="text-s list-none flex items-center justify-end">
                            <li @click="${() => {
                                if (this.searchWrapper) {
                                    (this.searchWrapper as SearchWrapper).showWrapper();
                                }
                            }}">
                                <vaadin-icon class="text-l mt-s cursor-pointer" icon="lumo:search"></vaadin-icon>
                            </li>
                            ${isLoggedIn()
                                    ? html`
                                        ${!appStore.isBackendUser ? html`
                                            <li
                                                    class="text-body"
                                                    @click="${() => {
                                                        Router.go('my-account');
                                                    }}"
                                            >
                                                <vaadin-icon icon="lumo:user"
                                                             class="text-xl mt-s cursor-pointer"></vaadin-icon>
                                            </li>` : html``}
                                        <li
                                                class="mt-01 text-body"
                                                @click="${() => {
                                                    this.logout();
                                                }}"
                                        >
                                            <vaadin-icon icon="vaadin:power-off"
                                                         class="text-s mt-s cursor-pointer"></vaadin-icon>
                                        </li>

                                        ${appStore.isBackendUser
                                                ? html`
                                                    <li
                                                            class="mt-01 cursor-pointer"
                                                            @click="${() => {
                                                                Router.go('/secured/dashboard');
                                                            }}"
                                                    >
                                                        <vaadin-icon icon="vaadin:dashboard"
                                                                     class="text-s mt-s"></vaadin-icon>
                                                    </li>`
                                                : ''}`
                                    : html`
                                        <li>
                                            <a aria-label="Login / Register" href="/login-register" class="text-body">
                                                <vaadin-icon icon="lumo:user" class="text-xl mt-s"></vaadin-icon>
                                            </a>
                                        </li>`}


                            <li>
                                <a aria-label="Your WishList" href="/wishlist" class="text-body">
                                    <vaadin-icon class="mt-s" icon="vaadin:heart"></vaadin-icon>
                                    ${appStore.wishlistItemCount > 0
                                            ? html`<span class="cart-badge">${appStore.wishlistItemCount}</span>`
                                            : ''}
                                </a>
                            </li>
                            <li>
                                <a aria-label="Your Cart" href="/cart" class="text-body">
                                    <vaadin-icon class="mt-s" icon="vaadin:cart"></vaadin-icon>
                                    ${cartQuantity > 0
                                            ? html`<span class="cart-badge">${cartQuantity}</span>`
                                            : ''}</a>
                            </li>
                            <li>
                                <a aria-label="Zalo" href="#" class="text-body">
                                    <img class="w-s mt-m" src="/icons/zalo_icon.png" alt="">
                                </a>
                            </li>
                        </ul>
                    </div>
                </div>
                <div class="flex justify-between">
                    <div class="hamburger-container cursor-pointer" @click="${() => {
                        this.firstLoad = false;
                        this.showAllCategories = true;
                    }}">
                        <div class="hamburger">
                            <div></div>
                        </div>
                    </div>
                    <ul class="flex-1 list-none flex justify-center main-menu-container">
                        <li class="p-m font-bold text-l" @click="${() => Router.go('/')}">Home</li>
                        ${!isXSScreen && this.featuredCategories && this.featuredCategories.length > 0
                                ? html`
                                    ${this.featuredCategories.map((cat) => {
                                        var subCats = cat.subCategories;
                                        return html`
                                            <li class="p-m font-bold text-l"
                                                @click="${() => Router.go('/shop/' + cat.id)}">
                                                ${cat.category}
                                                ${subCats && subCats.length > 0
                                                        ? html`
                                                            <ul class="sub-menu list-none bg-base">
                                                                ${subCats.map(
                                                                        (subCat) => html`
                                                                            <li>
                                                                                <a class="text-body"
                                                                                   href="/shop/${subCat?.id}">${subCat?.category}</a>
                                                                            </li>
                                                                        `
                                                                )}
                                                            </ul>
                                                        `
                                                        : ''}
                                            </li>`;
                                    })}
                                `
                                : ''}
                        <li class="p-m font-bold text-l" @click="${() => Router.go('/shop/')}">Shop</li>
                    </ul>
                </div>

                ${!this.firstLoad && this.menuCategories && this.menuCategories.length > 0 ? html`
                    <div class="all-categories bg-base flex flex-col border-r border-contrast-30 w-25 w-xs-70 fixed min-h-100vh shadow-s ${this.showAllCategories ? 'animateSlideIn' : 'animateSlideOut'}">
                        <div class="flex items-center p-l border-b">
                            <h5 class="flex-1">All Categories</h5>
                            <vaadin-icon class="text-xl mb-xs cursor-pointer" icon="lumo:cross" @click="${() => {
                                this.hideAllCategories();
                            }}"></vaadin-icon>
                        </div>
                        <div class="flex items-start flex-1">
                            <ul class="flex-1 list-none flex flex-col justify-center main-menu-container">
                                ${isXSScreen && this.featuredCategories && this.featuredCategories.length > 0 ? html`
                                    ${this.featuredCategories.map(cat => {
                                        return html`
                                            <li class="pl-l pt-l font-bold text-l"
                                                @click="${() => {
                                                    Router.go('/shop/' + cat.id);
                                                    this.hideAllCategories();
                                                }}">
                                                ${cat.category}
                                            </li>`;
                                    })}
                                ` : ''}
                                ${this.menuCategories.map((cat) => {
                                    if (cat.category.toLowerCase() === "uncategorized") {
                                        return '';
                                    }

                                    return html`
                                        <li class="pl-l pt-l font-bold text-l"
                                            @click="${() => {
                                                Router.go('/shop/' + cat.id);
                                                this.hideAllCategories();
                                            }}">
                                            ${cat.category}
                                        </li>`;
                                })}
                            </ul>
                        </div>
                    </div>` : ''}
            </div>
            <search-wrapper id="search-wrapper"></search-wrapper>

            <vaadin-dialog
                    theme="no-padding"
                    .noCloseOnEsc="${true}"
                    .noCloseOnOutsideClick="${true}"
                    header-title="Select nearest store to you!"
                    .opened="${this.showStoreSelectionPopUp}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.showStoreSelectionPopUp = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderDialog, [this.warehouses])}
            ></vaadin-dialog>
        `;
    }

    async logout() {
        await logout();
        AppNotification.showSuccess('Successfully logged out');
        Router.go('/');
        window.location.reload();
    }

    async connectedCallback() {
        super.connectedCallback();
        this.featuredCategories = await ProductCategoryEndpoint.getFeaturedCategories();
        this.menuCategories = await ProductCategoryEndpoint.getInMenuCategories();
        this.warehouses = await WarehouseEndpoint.getAllWarehouses();

        if ((!warehouseStore.warehouseId || warehouseStore.warehouseId <= 0) && !appStore.isBackendUser) {
            this.showStoreSelectionPopUp = true;
        }
    }

    private renderDialog = () => html`
        <div class="flex flex-col">
            ${this.warehouses.map(warehouse => {
                return html`
                    <div class="${warehouseStore.warehouseId == warehouse.id ? 'bg-blue text-primary-contrast' : ''} p-m border border-contrast-10 cursor-pointer"
                         @click="${() => {
                             warehouseStore.setWarehouse(warehouse.id!);
                             this.showStoreSelectionPopUp = false;
                         }}">
                        <h4 class="${warehouseStore.warehouseId == warehouse.id ? 'text-primary-contrast' : ''}">
                            ${warehouse.name}</h4>
                        <div class="flex gap-s text-m">
                            ${CommonUIUtils.parsePostalAddressInStringHTML(warehouse.address)}
                        </div>
                    </div>
                `;
            })}


        </div>

    `;

    private hideAllCategories() {
        this.firstLoad = false;
        this.showAllCategories = false;
    }
}