import {Router} from '@vaadin/router';
import {routes} from './routes';
import {appStore} from './stores/app-store';
import { register } from 'swiper/element/bundle';
import {languageStore} from "Frontend/stores/language-store";

register();
export const router = new Router(document.querySelector('#outlet'));

languageStore.initTranslation();
router.setRoutes(routes);
window.addEventListener('vaadin-router-location-changed', (e) => {
  appStore.setLocation((e as CustomEvent).detail.location);
  appStore.isHomePage = (e as CustomEvent).detail.location.pathname === "/" || (e as CustomEvent).detail.location.pathname === "/logout";
  const title = appStore.currentViewTitle;
  if (title) {
    document.title = title + ' | ' + appStore.applicationName;
  } else {
    document.title = appStore.applicationName;
  }

});


