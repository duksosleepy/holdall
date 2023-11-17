import {Flow} from '@vaadin/flow-frontend';
import {Route, Router} from '@vaadin/router';
import {isLoggedIn, logout} from './login/auth';
import './login/login-view';
import {AppNotification} from './utils/messages/show-notifications';
import './views/customer/individual-registration';
import './views/landing/landing-page';
import './views/main-layout';

const {serverSideRoutes} = new Flow({
    imports: () => import('../target/frontend/generated-flow-imports'),
});

export type ViewRoute = Route & {
    title?: string;
    icon?: string;
    requiresLogin?: boolean;
    children?: ViewRoute[];
};

export const views: ViewRoute[] = [
    // place routes below (more info https://vaadin.com/docs/latest/fusion/routing/overview)
    {
        title: 'Holdall | Online Shop',
        path: '',
        component: 'landing-page',
        icon: '',
    },
    {
        title: 'Contact',
        path: '/contact',
        component: 'contact-page',
        action: async () => {
            await import('./views/landing/storefront/contact-page');
        },
    },
    {
        title: 'My Account',
        path: '/my-account',
        component: 'my-account-view',
        action: async () => {
            await import('./views/customer/myaccount/my-account-page');
        },
    },
    {
        title: 'Checkout',
        path: '/checkout',
        component: 'checkout-page',
        action: async () => {
            await import('./views/customer/checkout-page');
        },
    },
    {
        title: 'Checkout',
        path: '/checkout/canceled/:orderid',
        component: 'checkout-page',
        action: async () => {
            await import('./views/customer/checkout-page');
        },
    },
    {
        title: 'Checkout',
        path: '/checkout/:paymentstatus',
        component: 'checkout-page',
        action: async () => {
            await import('./views/customer/checkout-page');
        },
    },
    {
        title: 'Payment Cancelled',
        path: '/canceled-payment',
        component: 'checkout-page',
        action: async () => {
            await import('./views/customer/checkout-page');
        },
    },
    {
        title: 'Your Cart',
        path: '/cart',
        component: 'cart-view',
        action: async () => {
            await import('./views/customer/cart-view');
        },
    },
    {
        title: 'Your Wishlist',
        path: '/wishlist',
        component: 'wishlist-view',
        action: async () => {
            await import('./views/customer/wishlist-view');
        },
    },
    {
        title: 'Exhange Request',
        path: '/exchange-cart/:soId',
        component: 'exhange-cart-view',
        action: async () => {
            await import('./views/customer/exchange-cart-view');
        },
    },
    {
        title: 'Exchange Checkout',
        path: '/exchange-checkout',
        component: 'exchange-checkout-page',
        action: async () => {
            await import('./views/customer/exchange-checkout-page');
        },
    },
    {
        title: 'Exchange Checkout',
        path: '/exchange-checkout/:paymentstatus',
        component: 'exchange-checkout-page',
        action: async () => {
            await import('./views/customer/exchange-checkout-page');
        },
    },
    {
        title: 'New Account Registration',
        path: '/account-registration',
        component: 'individual-registration',
        action: async () => {
            await import('./views/customer/individual-registration');
        },
    },
    {
        title: 'Product',
        path: 'product-view/:productPermanentLink',
        component: 'single-product-view',
        action: async () => {
            await import('./views/products/single-product-page');
        },
    },
    {
        title: 'Shop',
        path: 'shop/:categoryId',
        component: 'shop-page',
        action: async () => {
            await import('./views/shop/shop-page');
        },
    },
    {
        title: 'Shop',
        path: 'shop',
        component: 'shop-page',
        action: async () => {
            await import('./views/shop/shop-page');
        },
    },
    {
        title: 'Order Confirmed',
        path: '/order-confirmation',
        component: 'order-confirmation',
        action: async () => {
            await import('./views/customer/order-confirmation-page');
        },
    },
    {
        title: 'Password Recovry',
        path: '/password-recovery-request',
        component: 'password-recovery-view',
        action: async () => {
            await import('./views/user/password-recovery-request');
        },
    },
    {
        title: 'Password Recovry',
        path: 'recover-password/:userToken',
        component: 'recover-password-view',
        action: async () => {
            await import('./views/user/recoverpassword-view');
        },
    },
    {
        title: 'Order Tracking',
        path: '/track_order',
        component: 'track-order',
        action: async () => {
            await import('./views/landing/storefront/track-order');
        },
    },
    {
        title: 'Order Tracking',
        path: '/track_order/:orderNo',
        component: 'track-order',
        action: async () => {
            await import('./views/landing/storefront/track-order');
        },
    },
    {
        title: 'About Us',
        path: 'about-us',
        component: 'about-us',
        action: async () => {
            await import('./views/landing/storefront/about-us');
        },
    },
    {
        title: 'Promotions',
        path: 'promotions',
        component: 'promotions-page',
        action: async () => {
            await import('./views/landing/storefront/promotions');
        },
    },
    {
        title: 'Promotion',
        path: 'promotion-view/:promotionId',
        component: 'promotion-view-page',
        action: async () => {
            await import('./views/landing/storefront/promotion-view');
        },
    },
    {
        title: 'Blogs',
        path: 'blogs',
        component: 'blogs-page',
        action: async () => {
            await import('./views/landing/storefront/all-blogs');
        },
    },
    {
        title: 'Blog',
        path: 'blog-view/:blogId',
        component: 'blog-page',
        action: async () => {
            await import('./views/landing/storefront/blog-view');
        },
    },
    {
        title: "FAQ's",
        path: 'faqs',
        component: 'faq-page',
        action: async () => {
            await import('./views/landing/storefront/faq');
        },
    },
    {
        title: 'Terms And Conditions',
        path: 'terms-and-conditions',
        component: 'terms-and-conditions',
        action: async () => {
            await import('./views/landing/storefront/terms-and-conditions');
        },
    },
    {
        title: 'Payment Policy',
        path: 'payment-policy',
        component: 'payment-policy',
        action: async () => {
            await import('./views/landing/storefront/payment-policy');
        },
    },
    {
        title: 'Privacy Policy',
        path: 'privacy-policy',
        component: 'privacy-policy',
        action: async () => {
            await import('./views/landing/storefront/privacy-policy');
        },
    },
    {
        title: 'Shipping Policy',
        path: 'shipping-policy',
        component: 'shipping-policy',
        action: async () => {
            await import('./views/landing/storefront/shipping-policy');
        },
    },
    {
        title: 'Warranty Policy',
        path: 'warranty-policy',
        component: 'warranty-policy',
        action: async () => {
            await import('./views/landing/storefront/warranty-policy');
        },
    },
    {
        title: 'Logged Out',
        path: '/logout',
        component: 'landing-page',
        action: async () => {
            if (isLoggedIn()) {
                await logout();
                AppNotification.showSuccess('Successfully logged out!');
                Router.go('/');
                window.location.reload();
            }
            await import('./views/landing/landing-page');
        },

    },
    {
        title: 'Logged Out',
        path: '/logoutbu',
        component: 'landing-page',
        action: async () => {
            if (isLoggedIn()) {
                await logout();
                Router.go('/app_login');
                AppNotification.showSuccess('Successfully logged out!');
            }
            await import('./views/landing/landing-page');
        },

    }
];

export const routes: ViewRoute[] = [
    {
        title: 'Login',
        path: '/app_login',
        component: 'login-view',
    },
    {
        path: '',
        component: 'main-layout',
        children: [...views],
    },
    {
        title: 'Checkout',
        path: 'vnpay/vnpay_return',
        component: 'vnpay-response-view',
        action: async () => {
            await import('./views/customer/vnpay-response-view');
        },
    },
    {
        title: 'Payment Success',
        path: 'fundiin/paymentsuccess',
        component: 'fundiin-response-success',
        action: async () => {
            await import('./views/customer/fundiin-response-success');
        },
    },
    {
        title: 'Payment Failed',
        path: 'fundiin/paymentfailed',
        component: 'fundiin-response-failed',
        action: async () => {
            await import('./views/customer/fundiin-response-failed');
        },
    },
    {
        title: 'Customer Login',
        path: '/customer-login',
        component: 'login-register-component',
        action: async () => {
            await import('./views/customer/login-register-component');
        },
    },
    {
        title: 'Customer Login / Register',
        path: '/login-register',
        component: 'login-register-component',
        action: async () => {
            await import('./views/customer/login-register-component');
        },
    },

    ...serverSideRoutes,
];