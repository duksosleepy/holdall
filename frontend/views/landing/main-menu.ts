import '@vaadin/dialog';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/login';
import {Router} from '@vaadin/router';
import {showNotification} from 'Frontend/../target/flow-frontend/a-notification';
import ProductCategory from 'Frontend/generated/com/xor/holdall/data/model/product/masters/ProductCategory';
import {ProductCategoryEndpoint} from 'Frontend/generated/endpoints';
import {isLoggedIn, logout} from 'Frontend/login/auth';
import {appStore} from 'Frontend/stores/app-store';
import {localCart} from 'Frontend/stores/local-cart';
import {AppComponent} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';

@customElement('main-menu')
export class MainMenu extends AppComponent {
    @state()
    featuredCategories: ProductCategory[] = [];

    @state()
    menuCategories: ProductCategory[] = [];

    @state()
    showRegisterDialog: boolean = false;

    searchTerm: string = '';

    @query('#mobile_checkbox')
    _mobileToggler: any;

    render() {
        var cartQuantity = 0;
        if (localCart.userCart) {
            localCart.userCart.forEach((cartItem) => {
                cartQuantity += +cartItem.quantity;
            });
        }

        let width = screen.width;
        var expandTopCat = appStore.expandedMenu && width > 768;

        return html`
            <div class="main-menu">
                <div class="top-menu">
                    <div class="container flex top-menu-inner justify-between">
                        <div class="flex items-center justify-start">
                            <h4 class="text-primary-contrast"></h4>
                        </div>
                        <div class="flex items-end justify-end">
                            <div></div>
                            <div>
                                <ul>
                                    <li>
                                        <a href="">CONTACT US</a>
                                    </li>
                                    <li>
                                        <a href="">help@example.com</a>
                                    </li>
                                    <li>
                                        <a href="">Mon-Sat, 11AM - 5PM</a>
                                    </li>
                                    <!--                                    <li>-->
                                    <!--                                        <a href="">+84&nbsp;7666717939 / 9665444672</a>-->
                                    <!--                                    </li>-->
                                    <li>
                                        <a href="/faqs">FAQ</a>
                                    </li>
                                    ${isLoggedIn()
                                            ? html`
                                                <li
                                                        @click="${() => {
                                                            this.logout();
                                                        }}"
                                                >
                                                    <a href="#">LOG OUT</a>
                                                </li>`
                                            : html``}
                                </ul>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="container menu-wrapper">
                    <div class="logo-container flex items-center">
                        <input id="mobile_checkbox" type="checkbox" class="toggler"/>
                        <div class="hamburger-container">
                            <div class="hamburger">
                                <div></div>
                            </div>
                        </div>

                        <div>
                            <a href="/"><img id="logo" src="/icons/logo.png" alt=""/></a>
                        </div>
                        <div class="flex-1 flex items-center justify-center hidden-s">
                            <vaadin-text-field
                                    theme="search-field"
                                    class="w-full"
                                    placeholder="Search for products"
                                    @value-changed=${(evt: CustomEvent) => {
                                        this.searchTerm = evt.detail.value;
                                    }}
                                    @keydown=${(evt: KeyboardEvent) => {
                                        if (evt.key === 'Enter' && this.searchTerm && this.searchTerm.length > 0) {
                                            Router.go('/shop/' + this.searchTerm);
                                        }
                                    }}
                            >
                                <vaadin-icon theme="search-field-icon" class="text-xs" slot="suffix"
                                             icon="vaadin:search"></vaadin-icon>
                            </vaadin-text-field>
                        </div>
                        <div class="cart-container">
                            <ul class="text-s">
                                ${appStore.loggedIn
                                        ? html`
                                            <li
                                                    class="mt-01"
                                                    @click="${() => {
                                                        Router.go('my-account');
                                                    }}"
                                            >
                                                <span class="text-m">My Account</span>
                                            </li>

                                            ${appStore.isBackendUser
                                                    ? html`
                                                        <li
                                                                class="mt-01"
                                                                @click="${() => {
                                                                    Router.go('/secured/dashboard');
                                                                }}"
                                                        >
                                                            <span class="text-m">Dashboard</span>
                                                        </li>`
                                                    : ''}`
                                        : html`
                                            <li class="mt-01">
                                                <a aria-label="Login / Register" href="/login-register">LOGIN /
                                                    REGISTER</a>
                                            </li>`}

                                <li>
                                    <a aria-label="Your Cart" href="/cart"
                                    >
                                        <vaadin-icon icon="vaadin:cart"></vaadin-icon>
                                        ${cartQuantity > 0
                                                ? html`<span class="cart-badge">${cartQuantity}</span>`
                                                : ''}</a
                                    >
                                </li>
                            </ul>
                        </div>
                        <div id="mobile-menu" @click=${() => this.mobileMeuClicked()}>
                            <ul>
                                ${this.featuredCategories && this.featuredCategories.length > 0
                                        ? html`
                                            <li>
                                                <a class="mmenu-item menu-title">Top Categories</a>
                                                <ul>
                                                    ${this.featuredCategories.map(
                                                            (fcat) =>
                                                                    html`
                                                                        <li>
                                                                            <a aria-label="Shop category ${fcat.category}"
                                                                               class="mmenu-item"
                                                                               href="/shop/${fcat.id}"
                                                                            >${fcat.category}</a
                                                                            >
                                                                        </li>`
                                                    )}
                                                </ul>
                                            </li>`
                                        : ''}
                            </ul>

                            <nav>
                                ${this.menuCategories && this.menuCategories.length > 0
                                        ? html`
                                            <ul>
                                                ${this.menuCategories.map((cat) => {
                                                    var subCats = cat.subCategories;
                                                    return html`
                                                        <li>
                                                            <a
                                                                    aria-label="Shop category ${cat.category}"
                                                                    class="mmenu-item menu-title"
                                                                    href="/shop/${cat?.id}"
                                                            >${cat.category}</a
                                                            >
                                                            ${subCats && subCats.length > 0
                                                                    ? html`
                                                                        <ul>
                                                                            ${subCats.map(
                                                                                    (subCat) => html`
                                                                                        <li>
                                                                                            <a
                                                                                                    aria-label="Shop category ${subCat?.category}"
                                                                                                    class="mmenu-item"
                                                                                                    href="/shop/${subCat?.id}"
                                                                                            >${subCat?.category}</a
                                                                                            >
                                                                                        </li>
                                                                                    `
                                                                            )}
                                                                        </ul>
                                                                    `
                                                                    : ''}
                                                        </li>`;
                                                })}

                                                <li class="menu-title-2-li">
                                                    <a class="mmenu-item menu-title-2" aria-label="Shop" href="/shop/">Shop</a>
                                                </li>
                                            </ul>`
                                        : ''}
                            </nav>
                        </div>
                    </div>
                </div>

                <div class="desktop-menu border-t border-contrast-10">
                    <div class="container main-menu-container">
                        ${this.featuredCategories && this.featuredCategories.length > 0
                                ? html`
                                    <ul class="categories">
                                        <li class="categories-container ${expandTopCat ? 'opened' : ''}">
                                            <vaadin-icon icon="lumo:menu"></vaadin-icon>
                                            <h4 class="text-primary-contrast">Top Categories</h4>
                                            <vaadin-icon icon="lumo:angle-down"></vaadin-icon>
                                            <ul class="sub-menu">
                                                ${this.featuredCategories.map(
                                                        (fcat) =>
                                                                html`
                                                                    <li
                                                                            @click="${() => {
                                                                                Router.go('/shop/' + fcat.id);
                                                                            }}"
                                                                    >
                                                                        <a href="/shop/${fcat.id}">${fcat.category}</a>
                                                                    </li>`
                                                )}
                                            </ul>
                                        </li>
                                    </ul>`
                                : ''}

                        <nav>
                            ${this.menuCategories && this.menuCategories.length > 0
                                    ? html`
                                        <ul>
                                            ${this.menuCategories.map((cat) => {
                                                var subCats = cat.subCategories;
                                                return html`
                                                    <li
                                                            @click="${() => {
                                                                Router.go('/shop/' + cat.id);
                                                            }}"
                                                    >
                                                        <h4><a href="/shop/${cat?.id}">${cat.category}</a></h4>
                                                        ${subCats && subCats.length > 0
                                                                ? html`
                                                                    <vaadin-icon icon="lumo:angle-down"></vaadin-icon>
                                                                    <ul class="sub-menu">
                                                                        ${subCats.map(
                                                                                (subCat) => html`
                                                                                    <li>
                                                                                        <a href="/shop/${subCat?.id}">${subCat?.category}</a>
                                                                                    </li>
                                                                                `
                                                                        )}
                                                                    </ul>
                                                                `
                                                                : ''}
                                                    </li>`;
                                            })}
                                            <li>
                                                <h4>
                                                    <a aria-label="Shop" href="/shop/">SHOP</a>
                                                </h4>
                                            </li>
                                            <li>
                                                <h4>
                                                    <a aria-label="Size Guide" href="/size-guide/">Size Guide</a>
                                                </h4>
                                            </li>
                                        </ul>`
                                    : ''}
                        </nav>
                        <div class="menu-special"></div>
                    </div>
                </div>
            </div>
        `;
    }

    mobileMeuClicked() {
        let checkBox = this._mobileToggler as HTMLInputElement;
        checkBox.checked = false;
    }

    async logout() {
        await logout();
        showNotification('Successfully logged out');
        Router.go('/');
        window.location.reload();
    }

    async connectedCallback() {
        super.connectedCallback();
        this.featuredCategories = await ProductCategoryEndpoint.getFeaturedCategories();
        this.menuCategories = await ProductCategoryEndpoint.getInMenuCategories();
    }
}