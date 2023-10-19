import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import "../components/bread-crumb-component";
import {BlogEndpoint} from "Frontend/generated/endpoints";
import {ProductItemListSlider} from "Frontend/views/products/product-items-list-slider";
import BlogData from "Frontend/generated/com/xor/holdall/data/model/blog/BlogData";
import {DateFormatter} from "Frontend/utils/date-formatter";
import {Router} from "@vaadin/router";
import {translate} from "lit-translate";
import {languageStore} from "Frontend/stores/language-store";

@customElement('blogs-page')
export class AllBlogs extends AnimationBase {

    @state()
    blogs: BlogData[] = [];

    render() {
        return html`
            <div class="px-xl" id="featured-categories-container-other">
                <img class="object-fit-cover object-bottom-left w-full rounded-l main-banner"
                     src="/images/page-headers/blog-header.jpg"
                     alt="About Us">
                <div class="py-xl my-xl flex justify-between items-start">
                    <div class="flex-1 flex px-xl gap-m mt-xl">
                        <h1 class="font-size-landing">${translate("menus.blog")}</h1>
                        <span class="text-secondary pt-m text-s">${translate("blogsub")}.</span>
                    </div>
                </div>

                ${this.blogs && this.blogs.length > 0 ?
                        html`
                            <div class="grid grid-cols-3 gap-l py-xl my-xl grid-cols-1-xs">
                                ${this.blogs.map(blogData => {
                                    let bgImage = '/images/no-image.png';
                                    if (blogData.featuredImage) {
                                        bgImage = '/app_uploads/media/' + blogData.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')
                                    }

                                    let selectedLang = languageStore.selectedLanguage;
                                    let blogTitle = blogData.title;
                                    if (selectedLang == "vn" && blogData.titleVn && blogData.titleVn.length > 0) {
                                        blogTitle = blogData.titleVn;
                                    }

                                    return html`
                                        <div class="flex flex-col relative rounded-l cursor-pointer"
                                             @click="${() => Router.go("/blog-view/" + blogData.id)}">
                                            <img class="rounded-l object-fit-cover"
                                                 src="${bgImage}" alt="${blogData.title}">
                                            <div class="flex flex-col gap-xs py-l z-index-1 ">
                                                <h1 class="m-0">${blogTitle}</h1>
                                                <span class="text-secondary text-s">
                                                    ${DateFormatter.formatDateFromStr(blogData.creationDate!)}
                                                </span>
                                            </div>
                                        </div>`;
                                })}
                            </div>` :
                        html``}

            </div>
            <div class="my-xl"></div>
        `;
    }

    async connectedCallback() {
        super.connectedCallback();
        this.blogs = await BlogEndpoint.getAllBlogData();
        this.scrollToTop();
    }
}