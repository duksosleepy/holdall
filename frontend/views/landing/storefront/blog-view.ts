import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import '@vaadin/details';
import {
    AfterEnterObserver,
    BeforeEnterObserver,
    EmptyCommands,
    PreventAndRedirectCommands,
    Router,
    RouterLocation
} from "@vaadin/router";
import "../components/bread-crumb-component";
import BlogData from "Frontend/generated/com/xor/holdall/data/model/blog/BlogData";
import {BlogEndpoint} from "Frontend/generated/endpoints";
import {unsafeHTML} from "lit-html/directives/unsafe-html.js";
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";

@customElement('blog-page')
export class BlogView extends AnimationBase implements AfterEnterObserver, BeforeEnterObserver {

    @state()
    blogId: number = -1;

    @state()
    foundBlog: BlogData | undefined = undefined;

    @state()
    otherBlogs: BlogData[] = [];

    @state()
    loadingData: boolean = false;

    render() {
        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        let smallLaptop = (window.screen.width < 1025);

        if (!this.foundBlog) {
            return html`
                <bread-crumb-component .crumbText="${'Blog'}"></bread-crumb-component>
                <div class="container flex gap-l">
                    <div class="flex flex-col mt-xl p-xl gap-l flex-1">
                        <div class="bg-error-10 border border-error-50 rounded-l p-l">
                            <h3 class="text-error">Unable to find article</h3>
                        </div>
                    </div>
                </div>
            `;
        }

        return html`
            <bread-crumb-component .crumbText="${'Blog'}"></bread-crumb-component>
            <div class="container flex gap-l ${smallLaptop ? 'flex-col' : ''}">
                <div class="flex flex-col mt-xl p-xl gap-l flex-1">
                    ${this.foundBlog.featuredImage && this.foundBlog.featuredImage.mediaPath!.length > 0
                            ? html`<img
                                    src="${'app_uploads/media/' + this.foundBlog.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                    alt="${this.foundBlog.title}" height="500px"
                            />`
                            : html`<img src="/images/no-image.png"
                                        alt="${this.foundBlog.title}" height="500px"/>`}
                    <div class="flex flex-col">
                        <h3>${this.foundBlog.title}</h3>
                        <span><strong>Author:</strong> ${this.foundBlog.authorName}</span>
                    </div>
                    <div>
                        ${unsafeHTML(this.foundBlog.content)}
                    </div>
                </div>
                ${this.otherBlogs.length > 0 ? html`
                    <div class="flex flex-col ${smallLaptop ? 'p-xl flex-1 pt-0' : 'pt-xl mt-xl w-30'}">
                        <h2>More Blogs</h2>
                        <ul class="list-none p-0">
                            ${this.otherBlogs.map(oBlogData => {
                                return html`
                                    <li class="cursor-pointer"
                                        @click="${(evt: CustomEvent) => Router.go("/blog-view/" + oBlogData.id)}">
                                        <div class="flex gap-s border-contrast-30 border-b py-m">
                                            ${oBlogData.featuredImage && oBlogData.featuredImage.mediaPath!.length > 0
                                                    ? html`<img
                                                            src="${'app_uploads/media/' + oBlogData.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                            alt="${oBlogData.title}" height="70px"
                                                    />`
                                                    : html`<img src="/images/no-image.png"
                                                                alt="${oBlogData.title}" height="70px"/>`}
                                            <div>
                                                <h3>
                                                    ${oBlogData.title}
                                                </h3>
                                                <span>By: ${oBlogData.authorName}</span>
                                            </div>
                                        </div>
                                    </li>
                                `;
                            })}
                        </ul>
                    </div>` : ''}

            </div>
        `;
    }

    onAfterEnter(_location: RouterLocation, _commands: EmptyCommands, _router: Router) {
        this.updateComplete.then(() => {
            let outlet = document.getElementById('outlet');
            if (outlet) {
                outlet.scrollTo({
                    top: 0,
                    left: 0,
                    behavior: 'smooth',
                });
            }
        });
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        this.blogId = Number(_location.params.blogId);
        await this.loadBlog();
    }


    async connectedCallback() {
        super.connectedCallback();
    }

    private async loadBlog() {
        this.loadingData = true;
        this.foundBlog = await BlogEndpoint.getById(this.blogId);
        this.otherBlogs = await BlogEndpoint.getAllBlogDataBut([this.blogId]);

        if (this.foundBlog.seoDetails && this.foundBlog.seoDetails.metaKeywords && this.foundBlog.seoDetails.metaKeywords.length > 0) {
            CommonUIUtils.addKeywordsToMeta(this.foundBlog.seoDetails.metaKeywords);
        }

        if (this.foundBlog.seoDetails && this.foundBlog.seoDetails.metaDescription && this.foundBlog.seoDetails.metaDescription.length > 0) {
            CommonUIUtils.addDescriptionToMeta(this.foundBlog.seoDetails.metaDescription);
        }

        this.loadingData = false;
    }
}
