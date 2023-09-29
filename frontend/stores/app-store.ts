import {RouterLocation} from '@vaadin/router';
import Customer from 'Frontend/generated/com/xor/holdall/data/model/user/customer/Customer';
import AppUser from 'Frontend/generated/com/xor/groundwork/domain/model/user/AppUser';
import {CustomerWishListEndpoint, UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {isLoggedIn, logout} from 'Frontend/login/auth';
import {makeAutoObservable, runInAction} from 'mobx';
import {customerCart} from './customer-cart';

interface PopupDisplayed {
    popUpDisplayed: boolean;
    timestamp: number;
}

const TEN_MIN_MS = 600000;

export class AppStore {
    applicationName = 'Holdall | Online Shop';
    location = '';
    currentViewTitle = '';
    currentViewPath = '';
    isHomePage = false;
    popupDisplayed: PopupDisplayed | undefined = undefined;
    isSystemAdmin = false;
    isContributor = false;
    isEditor = false;
    isBackendUser = false;
    isWarehouseManager = false;
    isWarehouseEmployee = false;
    currentUser: AppUser = {} as AppUser;
    currentCustomer: Customer = {} as Customer;
    wishlistItemCount = -1;
    private POP_UP_DISPLAYED_KEY = 'POP_UP_DISPLAYED';

    constructor() {
        makeAutoObservable(this);
        runInAction(() => {
            this.updateCurrentUser().then();
        });
    }

    async updateCurrentUser() {
        try {
            let loggedInAtServer = await UserInfoEndpoint.isUserLoggedIn();
            if (loggedInAtServer) {
                this.currentUser = await UserInfoEndpoint.getCurrentUserInfo();
                this.currentCustomer = await UserInfoEndpoint.getCurrentCustomerInfo();
                this.isBackendUser = await UserInfoEndpoint.isCurrentUserHasAnyRole([
                    'ROLE_ADMIN',
                    'ROLE_THIRD_PARTY_COMPANY_ADMIN',
                    'ROLE_CONTRIBUTOR',
                    'ROLE_EDITOR',
                    'ROLE_VIEWER',
                    'ROLE_STORE_MANAGER',
                    'ROLE_STORE_EMPLOYEE'
                ]);
                this.isWarehouseManager = await UserInfoEndpoint.isCurrentUserHasAnyRole([
                    'ROLE_STORE_MANAGER'
                ]);
                this.isWarehouseEmployee = await UserInfoEndpoint.isCurrentUserHasAnyRole([
                    'ROLE_STORE_EMPLOYEE'
                ]);

                this.isContributor = await UserInfoEndpoint.isCurrentUserHasAnyRole(['ROLE_CONTRIBUTOR']);
                this.isEditor = await UserInfoEndpoint.isCurrentUserHasAnyRole(['ROLE_EDITOR']);
                this.isSystemAdmin = await UserInfoEndpoint.isCurrentUserHasAnyRole(['ROLE_ADMIN']);
                await this.updateWishListCount();
            } else if (isLoggedIn()) {
                await logout();
            }
        } catch (e) {
        }
    }

    async customerLoggedIn() {
        await this.updateCurrentUser();
        await customerCart.synchronizeCart();
    }

    customerLoggedOut() {
        this.currentUser = {} as AppUser;
        this.currentCustomer = {} as Customer;
        customerCart.resetCart();
    }

    setLocation(location: RouterLocation) {
        const serverSideRoute = location.route?.path == '(.*)';
        if (location.route && !serverSideRoute) {
            this.location = location.route.path;
        } else if (location.pathname.startsWith(location.baseUrl)) {
            this.location = location.pathname.substr(location.baseUrl.length);
        } else {
            this.location = location.pathname;
        }
        if (serverSideRoute) {
            this.currentViewTitle = document.title; // Title set by server
        } else {
            this.currentViewTitle = (location?.route as any)?.title || '';
        }

        const pathName = location.pathname;
        if (pathName) {
            this.currentViewPath = pathName;
        } else {
            this.currentViewPath = '';
        }

    }

    setPopupDisplayed(popupDisplayed: boolean) {
        this.popupDisplayed = {popUpDisplayed: popupDisplayed, timestamp: new Date().getTime()};
        localStorage.setItem(this.POP_UP_DISPLAYED_KEY, JSON.stringify(this.popupDisplayed));
    }

    shallDisplayPopup(): boolean {
        var result = false;
        if (this.popupDisplayed && !this.popupDisplayed.popUpDisplayed) {
            result = true;
        } else {
            if (this.popupDisplayed) {
                var tenMinPast = new Date().getTime() - this.popupDisplayed.timestamp > TEN_MIN_MS;
                if (tenMinPast) {
                    result = true;
                    this.setPopupDisplayed(true);
                }
            } else {
                result = true;
            }
        }

        return result;
    }

    async updateWishListCount() {
        if (isLoggedIn()) {
            this.wishlistItemCount = await CustomerWishListEndpoint.getWishListItemCount();
        }
    }
}

export const appStore = new AppStore();