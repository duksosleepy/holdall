import '@vaadin/dialog';
import '@vaadin/icon';
import '@vaadin/vaadin-lumo-styles/vaadin-iconset.js';
import '@vaadin/icons';
import '@vaadin/login';
import '@vaadin/text-field';
import {Router} from '@vaadin/router';
import ProductCategory from 'Frontend/generated/com/xor/holdall/data/model/product/masters/ProductCategory';
import {ProductCategoryEndpoint, WarehouseEndpoint} from 'Frontend/generated/endpoints';
import {isLoggedIn} from 'Frontend/login/auth';
import {appStore} from 'Frontend/stores/app-store';
import {customerCart} from 'Frontend/stores/customer-cart';
import {AppComponent} from 'Frontend/view';
import {html, PropertyValues} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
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
    forMenCategories: ProductCategory[] = [];

    @state()
    forWomenCategories: ProductCategory[] = [];

    @query("#search-wrapper")
    searchWrapper: any;

    @query("#desktop-menu")
    desktopMenu: any;

    @query("#sticky-menu")
    stickyMenu: any;

    @state()
    showStoreSelectionPopUp = false;
    @state()
    warehouses: Warehouse[] = [];
    @state()
    private showSearch = false;
    @state()
    private showMobileMenu = false;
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
        let isSmallScreen = false;
        if (window.screen) {
            isXSScreen = window.screen.availWidth < 500;
            isSmallScreen = window.screen.availWidth < 1025;
        }

        return html`
            <div id="desktop-menu" class="flex flex-col desktop-menu hidden-s">
                <div class="flex justify-between items-center pt-l">
                    <div class="flex-1 flex">
                        <ul class="list-none flex m-0 p-0 pl-xl gap-s">
                            ${warehouseStore.warehouseId ? html`
                                <li class="${appStore.isHomePage ? 'text-primary-contrast' : ''}  px-m cursor-pointer font-bold"
                                    @click="${() => {
                                        this.showStoreSelectionPopUp = true;
                                    }}">
                                    Change Store
                                </li>` : html`
                                <li class="${appStore.isHomePage ? 'text-primary-contrast' : ''} px-m  cursor-pointer font-bold"
                                    @click="${() => {
                                        this.showStoreSelectionPopUp = true;
                                    }}">
                                    Select Store
                                </li>`}
                        </ul>
                        <span class="flex-1 ${appStore.isHomePage ? 'text-primary-contrast' : ''} text-center hidden-s">Sign up <b>GET 20%</b> OFF for your first order.
                            ${!isSmallScreen ? html`<a class="text-body font-bold"
                                                       href="/account-registration">Sign up now</a>` : ''}</span>
                    </div>
                    <ul class="list-none flex m-0 p-0 pr-xl hidden-s">
                        <li class="${appStore.isHomePage ? 'text-primary-contrast' : ''} border-r border-white px-m">
                            <a class="${appStore.isHomePage ? 'text-primary-contrast' : 'text-body'}" href="/contact">Contact
                                us</a>
                        </li>
                        <li class="${appStore.isHomePage ? 'text-primary-contrast' : ''} border-r border-white px-m">
                            <a class="${appStore.isHomePage ? 'text-primary-contrast' : 'text-body'}"
                               href="/faqs">FAQ?</a>
                        </li>
                        ${isLoggedIn() ?
                                html`
                                    <li class="${appStore.isHomePage ? 'text-primary-contrast' : ''} border-r border-white px-m">
                                        <a class="${appStore.isHomePage ? 'text-primary-contrast' : 'text-body'}"
                                           href="/my-account">Your Account</a>
                                    </li>
                                    <li class="${appStore.isHomePage ? 'text-primary-contrast' : ''} px-m">
                                        <a class="${appStore.isHomePage ? 'text-primary-contrast' : 'text-body'}"
                                           href="/logout">Logout</a>
                                    </li>` :
                                html`
                                    <li class="${appStore.isHomePage ? 'text-primary-contrast' : ''} border-r border-white  px-m">
                                        <a class="${appStore.isHomePage ? 'text-primary-contrast' : 'text-body'}"
                                           href="/login-register">Sign in</a>
                                    </li>
                                `}
                        <li class="${appStore.isHomePage ? 'text-primary-contrast' : ''} px-m flex gap-xs items-center hidden-s">
                            <span class="${appStore.isHomePage ? 'text-primary-contrast' : ''}">Language:</span>
                            <img class="cursor-pointer"
                                 @click="${(evt: any) => console.warn(evt)}" src="/icons/vn-flag.png"
                                 alt="Language Vietnamese">
                        </li>
                    </ul>
                </div>
                <div id="sticky-menu" class="flex items-center sticky-menu px-m">
                    <div class="flex justify-center logo-container">
                        <a href="/"><img id="logo" src="/icons/logo-horizontal.png" alt=""/></a>
                    </div>
                    <ul class="flex-1 list-none flex justify-center main-menu-container h-full">
                        <li class="flex items-center text-l" @click="${() => Router.go('/')}">Home</li>
                        <li class="flex items-center text-l" @click="${() => Router.go('/shop/')}">
                            Shop
                            ${!isXSScreen && this.featuredCategories && this.featuredCategories.length > 0
                                    ? html`
                                        <div class="sub-menu bg-base shadow-xs flex gap-l">
                                            <div class="flex">
                                                <div class="flex flex-col gap-m  p-xl">
                                                    <span class="text-xl font-bold">New & Featured</span>
                                                    <div class="flex flex-col gap-m">
                                                        <a class="text-body" href="">Best Seller</a>
                                                        <a class="text-body" href="">Trending</a>
                                                        <a class="text-body" href="">New Arrival</a>
                                                    </div>
                                                </div>
                                                ${(this.featuredCategories && this.featuredCategories.length > 0) ? html`
                                                    <div class="flex flex-col gap-m  p-xl">
                                                        <span class="text-xl font-bold">Categories</span>
                                                        <div class="flex flex-col gap-m">
                                                            ${this.featuredCategories.map(cat => {
                                                                return html`<a class="text-body" href="/shop/${cat.id}">${cat.category}</a>`;
                                                            })}
                                                        </div>
                                                    </div>` : ''}
                                                ${(this.forMenCategories && this.forMenCategories.length > 0) ? html`
                                                    <div class="flex flex-col gap-m  p-xl">
                                                        <span class="text-xl font-bold">For Men</span>
                                                        <div class="flex flex-col gap-m">
                                                            ${this.forMenCategories.map(cat => {
                                                                return html`<a class="text-body" href="/shop/${cat.id}">${cat.category}</a>`;
                                                            })}
                                                        </div>
                                                    </div>` : ''}
                                                ${(this.forWomenCategories && this.forWomenCategories.length > 0) ? html`
                                                    <div class="flex flex-col gap-m  p-xl">
                                                        <span class="text-xl font-bold">For Women</span>
                                                        <div class="flex flex-col gap-m">
                                                            ${this.forWomenCategories.map(cat => {
                                                                return html`<a class="text-body" href="/shop/${cat.id}">${cat.category}</a>`;
                                                            })}
                                                        </div>
                                                    </div>` : ''}
                                                <div class="flex-1 p-xl">
                                                    <div class="py-l border-l border-contrast-10 flex justify-center items-center">
                                                        <img class="w-240" src="/images/menu-bag.jpeg"
                                                             alt="Menu Featured">
                                                    </div>
                                                </div>
                                            </div>

                                        </div>`
                                    : ''}
                        </li>
                        <li class="flex items-center text-l" @click="${() => Router.go('/promotions/')}">Promotions</li>
                        <li class="flex items-center text-l" @click="${() => Router.go('/about-us/')}">About us</li>
                        <li class="flex items-center text-l" @click="${() => Router.go('/blogs/')}">Blog</li>
                        <li class="flex items-center text-l" @click="${() => Router.go('/account-registration/')}">
                            Membership
                        </li>
                    </ul>
                    <div class="cart-container">
                        <ul class="text-s list-none flex items-center justify-end">
                            <li @click="${() => {
                                if (this.searchWrapper) {
                                    (this.searchWrapper as SearchWrapper).showWrapper();
                                }
                            }}">
                                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
                                     fill="none">
                                    <path d="M12.8492 18.5C12.2183 18.6629 11.5568 18.7495 10.875 18.7495C6.52576 18.7495 3 15.2238 3 10.8745C3 6.52527 6.52576 2.99951 10.875 2.99951C15.2242 2.99951 18.75 6.52527 18.75 10.8745C18.75 11.611 18.6489 12.3239 18.4598 13C18.2605 13.7126 17.9636 14.3844 17.5842 15C17.3163 15.4347 17.0074 15.8414 16.6628 16.2147"
                                          stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                    <path d="M16.4431 16.4434L20.9994 20.9997" stroke="#010626" stroke-linecap="round"
                                          stroke-linejoin="round"/>
                                </svg>
                            </li>
                            <li>
                                <a aria-label="Your WishList" href="/wishlist" class="text-body">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
                                         fill="none">
                                        <path d="M12 20.25C12 20.25 2.625 15 2.625 8.62501C2.62519 7.49826 3.01561 6.40635 3.72989 5.53493C4.44416 4.66351 5.4382 4.06636 6.54299 3.84501C7.64778 3.62367 8.79514 3.79179 9.78999 4.32079C10.7848 4.84979 11.5658 5.70702 12 6.74673C12.4342 5.70701 13.2152 4.84979 14.21 4.32079C15.2049 3.79179 16.3522 3.62367 17.457 3.84501C18.5618 4.06636 19.5558 4.66351 20.2701 5.53493C20.9844 6.40635 21.3748 7.49826 21.375 8.62501C21.375 11.2103 19.8331 13.6107 18 15.5508C17.0195 16.5885 15.9558 17.4946 15 18.2269C13.3364 19.5016 12 20.25 12 20.25Z"
                                              stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                        <path d="M16 6C16.8249 6.16098 17.5671 6.59527 18.1005 7.22903C18.6338 7.86279 18.9253 8.6569 18.9254 9.47636"
                                              stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                    </svg>
                                    ${appStore.wishlistItemCount > 0
                                            ? html`<span class="cart-badge">${appStore.wishlistItemCount}</span>`
                                            : ''}
                                </a>
                            </li>
                            <li>
                                <a aria-label="Your Cart" href="/cart" class="text-body">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
                                         fill="none">
                                        <path d="M0.75 2.25H2.44258C2.61816 2.25 2.78816 2.3116 2.92299 2.42406C3.05782 2.53652 3.14892 2.69273 3.18041 2.86545L5.55453 15.8846C5.58603 16.0573 5.67713 16.2135 5.81195 16.3259C5.94678 16.4384 6.11679 16.5 6.29236 16.5H18.466C18.6417 16.5 18.8117 16.4383 18.9466 16.3258C19.0814 16.2132 19.1725 16.0569 19.2039 15.8841L20.8393 6.88409C20.859 6.77601 20.8546 6.66494 20.8266 6.55872C20.7986 6.45251 20.7476 6.35374 20.6772 6.26941C20.6068 6.18508 20.5188 6.11724 20.4193 6.07068C20.3198 6.02413 20.2113 6 20.1014 6H9"
                                              stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                        <path d="M6.75 21.75C7.57843 21.75 8.25 21.0784 8.25 20.25C8.25 19.4216 7.57843 18.75 6.75 18.75C5.92157 18.75 5.25 19.4216 5.25 20.25C5.25 21.0784 5.92157 21.75 6.75 21.75Z"
                                              fill="#010626"/>
                                        <path d="M18 21.75C18.8284 21.75 19.5 21.0784 19.5 20.25C19.5 19.4216 18.8284 18.75 18 18.75C17.1716 18.75 16.5 19.4216 16.5 20.25C16.5 21.0784 17.1716 21.75 18 21.75Z"
                                              fill="#010626"/>
                                    </svg>
                                    ${cartQuantity > 0
                                            ? html`<span class="cart-badge">${cartQuantity}</span>`
                                            : ''}</a>
                            </li>
                        </ul>
                    </div>
                </div>
            </div>

            <div class="menu-wrapper mobile-menu">
                <input id="mobile_checkbox" type="checkbox" class="toggler ${this.showMobileMenu ? "hidden" : ""}"
                       @click="${() => {
                           this.firstLoad = false;
                           this.showMobileMenu = true;
                       }}"/>

                <div class="flex justify-between items-center">
                    <div class="hamburger-container cursor-pointer ${this.showMobileMenu ? "hidden" : ""}">
                        <div class="hamburger">
                            <div></div>
                        </div>
                    </div>
                    <div class="flex justify-center logo-container">
                        <a href="/" class="pt-s"><img id="logo" src="/icons/logo-horizontal.png" alt=""/></a>
                    </div>
                    <div class="cart-container pt-s">
                        <ul class="text-s list-none flex items-center justify-end">
                            <li @click="${() => {
                                if (this.searchWrapper) {
                                    (this.searchWrapper as SearchWrapper).showWrapper();
                                }
                            }}">
                                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
                                     fill="none">
                                    <path d="M12.8492 18.5C12.2183 18.6629 11.5568 18.7495 10.875 18.7495C6.52576 18.7495 3 15.2238 3 10.8745C3 6.52527 6.52576 2.99951 10.875 2.99951C15.2242 2.99951 18.75 6.52527 18.75 10.8745C18.75 11.611 18.6489 12.3239 18.4598 13C18.2605 13.7126 17.9636 14.3844 17.5842 15C17.3163 15.4347 17.0074 15.8414 16.6628 16.2147"
                                          stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                    <path d="M16.4431 16.4434L20.9994 20.9997" stroke="#010626" stroke-linecap="round"
                                          stroke-linejoin="round"/>
                                </svg>
                            </li>
                            <li>
                                <a aria-label="Your WishList" href="/wishlist" class="text-body">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
                                         fill="none">
                                        <path d="M12 20.25C12 20.25 2.625 15 2.625 8.62501C2.62519 7.49826 3.01561 6.40635 3.72989 5.53493C4.44416 4.66351 5.4382 4.06636 6.54299 3.84501C7.64778 3.62367 8.79514 3.79179 9.78999 4.32079C10.7848 4.84979 11.5658 5.70702 12 6.74673C12.4342 5.70701 13.2152 4.84979 14.21 4.32079C15.2049 3.79179 16.3522 3.62367 17.457 3.84501C18.5618 4.06636 19.5558 4.66351 20.2701 5.53493C20.9844 6.40635 21.3748 7.49826 21.375 8.62501C21.375 11.2103 19.8331 13.6107 18 15.5508C17.0195 16.5885 15.9558 17.4946 15 18.2269C13.3364 19.5016 12 20.25 12 20.25Z"
                                              stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                        <path d="M16 6C16.8249 6.16098 17.5671 6.59527 18.1005 7.22903C18.6338 7.86279 18.9253 8.6569 18.9254 9.47636"
                                              stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                    </svg>
                                    ${appStore.wishlistItemCount > 0
                                            ? html`<span class="cart-badge">${appStore.wishlistItemCount}</span>`
                                            : ''}
                                </a>
                            </li>
                            <li>
                                <a aria-label="Your Cart" href="/cart" class="text-body">
                                    <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
                                         fill="none">
                                        <path d="M0.75 2.25H2.44258C2.61816 2.25 2.78816 2.3116 2.92299 2.42406C3.05782 2.53652 3.14892 2.69273 3.18041 2.86545L5.55453 15.8846C5.58603 16.0573 5.67713 16.2135 5.81195 16.3259C5.94678 16.4384 6.11679 16.5 6.29236 16.5H18.466C18.6417 16.5 18.8117 16.4383 18.9466 16.3258C19.0814 16.2132 19.1725 16.0569 19.2039 15.8841L20.8393 6.88409C20.859 6.77601 20.8546 6.66494 20.8266 6.55872C20.7986 6.45251 20.7476 6.35374 20.6772 6.26941C20.6068 6.18508 20.5188 6.11724 20.4193 6.07068C20.3198 6.02413 20.2113 6 20.1014 6H9"
                                              stroke="#010626" stroke-linecap="round" stroke-linejoin="round"/>
                                        <path d="M6.75 21.75C7.57843 21.75 8.25 21.0784 8.25 20.25C8.25 19.4216 7.57843 18.75 6.75 18.75C5.92157 18.75 5.25 19.4216 5.25 20.25C5.25 21.0784 5.92157 21.75 6.75 21.75Z"
                                              fill="#010626"/>
                                        <path d="M18 21.75C18.8284 21.75 19.5 21.0784 19.5 20.25C19.5 19.4216 18.8284 18.75 18 18.75C17.1716 18.75 16.5 19.4216 16.5 20.25C16.5 21.0784 17.1716 21.75 18 21.75Z"
                                              fill="#010626"/>
                                    </svg>
                                    ${cartQuantity > 0
                                            ? html`<span class="cart-badge">${cartQuantity}</span>`
                                            : ''}</a>
                            </li>
                        </ul>
                    </div>
                </div>

                ${!this.firstLoad ? html`
                    <div class="all-categories bg-base flex flex-col border-r border-contrast-30 w-25 w-xs-70 fixed top-0 min-h-100vh shadow-s ${this.showMobileMenu ? 'animateSlideIn' : 'animateSlideOut'}">
                        <vaadin-icon class="text-xl mb-xs cursor-pointer absolute right-5 top-5" icon="lumo:cross"
                                     @click="${() => {
                                         this.hideAllCategories();
                                     }}"></vaadin-icon>
                        <div class="flex items-start flex-1">
                            <ul class="flex-1 list-none flex flex-col justify-center main-menu-container">
                                ${isXSScreen ? html`
                                    <li class="pl-l pt-l font-bold text-l"
                                        @click="${() => {
                                    Router.go('/');
                                    this.hideAllCategories();
                                }}">
                                        Home
                                    </li>
                                    <li class="pl-l pt-l font-bold text-l"
                                        @click="${() => {
                                    Router.go('/shop/');
                                    this.hideAllCategories();
                                }}">
                                        Shop
                                    </li>
                                    <li class="pl-l pt-l font-bold text-l" @click="${() => {
                                    Router.go('/promotions/');
                                    this.hideAllCategories();
                                }}">Promotions</li>
                                    <li class="pl-l pt-l font-bold text-l" @click="${() => {
                                    Router.go('/about-us/');
                                    this.hideAllCategories();
                                }}">About us</li>
                                    <li class="pl-l pt-l font-bold text-l" @click="${() => {
                                    Router.go('/blogs/');
                                    this.hideAllCategories();
                                }}">Blog</li>
                                    <li class="pl-l pt-l font-bold text-l" @click="${() => {
                                    Router.go('/account-registration/');
                                    this.hideAllCategories();
                                }}">
                                        Membership
                                    </li>
                                ` : ''}
                            </ul>
                        </div>
                    </div>` : html``}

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
        Router.go('/logout');
    }

    async connectedCallback() {
        super.connectedCallback();
        this.featuredCategories = await ProductCategoryEndpoint.getFeaturedCategories();
        this.forMenCategories = await ProductCategoryEndpoint.getForMenCategories();
        this.forWomenCategories = await ProductCategoryEndpoint.getForWomenCategories();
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
        this.showMobileMenu = false;
    }

    protected updated(_changedProperties: PropertyValues) {
        if (!this.stickyMenu || !this.desktopMenu) {
            return;
        }

        let desktopM = this.desktopMenu as HTMLDivElement;
        let sticky = this.stickyMenu as HTMLDivElement;
        let observer = new IntersectionObserver(
            function (entries) {
                if (!entries[0].isIntersecting) {
                    sticky.style.transitionDuration = "0.6s";
                    sticky.style.transitionDelay = "0.2s";
                    sticky.style.top = "10px";
                } else {
                    sticky.style.transitionDuration = "0.2s";
                    sticky.style.transitionDelay = "0s";
                    sticky.style.top = "60px";
                }
            },
            {threshold: [0.4]}
        );

        observer.observe(desktopM);

    }
}