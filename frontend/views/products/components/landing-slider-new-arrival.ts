import {customElement, state} from 'lit/decorators.js';
import {AnimationBase} from "Frontend/view";
import HomepageProductsSlider from "Frontend/generated/com/xor/holdall/data/model/homepage/HomepageProductsSlider";
import {html} from "lit";
import {ApplicationSettingsEndpoint, HomePageEndpoint, ProductGroupEndpoint} from "Frontend/generated/endpoints";
import {ProductItemListSlider} from "Frontend/views/products/product-items-list-slider";
import '../product-items-list';
import '../product-items-list-slider';
import '@vaadin/tabs';
import '@vaadin/tabsheet';
import {warehouseStore} from "Frontend/stores/warehouse-store";
import ProductGroupMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductGroupMinimalData";
import ApplicationSettings from "Frontend/generated/com/xor/holdall/data/model/settings/ApplicationSettings";
import {Router} from "@vaadin/router";
import {translate} from "lit-translate";


@customElement('landing-slider-new-arrival')
export class LandingSliderNewArrival extends AnimationBase {
    render() {
        return html`
            <div class="landing-new-arrival-slider flex items-end justify-end">
                <div class="landing-new-arrival-slider-inner bg-base px-xl py-l flex flex-col">
                    <div class="p-l flex gap-l items-end flex-col-xs gap-0-xs items-start-xs">
                        <h1 class="m-0">${translate("global.new-arrival")}</h1>
                        <span class="text-secondary text-m pt-s">${translate("landing.new-arrival.subtitle")}</span>
                    </div>
                    <product-item-list-slider
                            .type=${ProductItemListSlider.NEW_ARRIVAL_TYPE}
                            .maxSlidesPerView768=${2}
                            .maxSlidesPerView1024=${3}
                            .maxSlidesPerView1440=${3}
                    ></product-item-list-slider>
                    <div class="p-l">
                        <vaadin-button theme="primary primary-frontend large" class="px-xl rounded-l cursor-pointer" @click="${() => Router.go("/shop")}">${translate("global.see-more")}</vaadin-button>
                    </div>

                </div>
            </div>
        `;
    }
}