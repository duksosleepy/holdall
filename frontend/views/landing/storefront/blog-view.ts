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
import {DateFormatter} from "Frontend/utils/date-formatter";
import {languageStore} from "Frontend/stores/language-store";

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
        let isXSScreen = false;
        if (window.screen) {
            isXSScreen = window.screen.availWidth < 500;
        }

        if (this.loadingData) {
            return html`
                <div class="xorapp-page-loading-indicator"></div>`;
        }

        let smallLaptop = (window.screen.width < 1025);

        if (!this.foundBlog) {
            return html`
                <div class="container flex gap-l">
                    <div class="flex flex-col mt-xl p-xl gap-l flex-1">
                        <div class="bg-error-10 border border-error-50 rounded-l p-l">
                            <h3 class="text-error">Unable to find article</h3>
                        </div>
                    </div>
                </div>
            `;
        }

        let selectedLang = languageStore.selectedLanguage;
        let blogTitle = this.foundBlog.title;
        if (selectedLang == "vn" && this.foundBlog.titleVn && this.foundBlog.titleVn.length > 0) {
            blogTitle = this.foundBlog.titleVn;
        }

        let blogContent = this.foundBlog.content;
        if (selectedLang == "vn" && this.foundBlog.contentVn && this.foundBlog.contentVn.length > 0) {
            blogContent = this.foundBlog.contentVn;
        }


        return html`
            <div class="flex gap-l flex-col p-xxxl pt-xl p-0-xs px-m-xs">
                <div class="flex flex-col gap-m flex-1">
                    <span class="text-m text-secondary">${DateFormatter.formatDateFromStr(this.foundBlog.creationDate!)}</span>
                    <h1 class="text-xxxl mb-0">${blogTitle}</h1>
                    <span><strong>Author:</strong> ${this.foundBlog.authorName}</span>
                    ${this.foundBlog.featuredImage && this.foundBlog.featuredImage.mediaPath!.length > 0
                            ? html`<img class="object-fit-cover rounded-l"
                                        src="${'app_uploads/media/' + this.foundBlog.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                        alt="${this.foundBlog.title}" height="${isXSScreen ? '300px': '500px'}"
                            />`
                            : html`<img src="/images/no-image.png"
                                        alt="${this.foundBlog.title}" height="${isXSScreen ? '300px': '500px'}"/>`}
                    <div class="pt-l">
                        ${unsafeHTML(blogContent)}
                    </div>
                </div>
                <div class="my-xl">
                    <h1>Other blog</h1>
                    ${this.otherBlogs.length > 0 ? html`
                        <blog-item-list-slider .ignore="${this.foundBlog.id}"></blog-item-list-slider>
                    ` : ''}
                </div>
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
