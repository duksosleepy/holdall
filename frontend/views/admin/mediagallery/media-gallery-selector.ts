import '@vaadin/tabs';
import '@vaadin/upload';
import '@vaadin/checkbox';
import '@vaadin/checkbox-group';
import {UploadFileRejectEvent} from '@vaadin/upload';
import AppMedia from 'Frontend/generated/com/xor/holdall/data/model/media/AppMedia';
import Pageable from 'Frontend/generated/dev/hilla/mappedtypes/Pageable';
import {AppMediaEndpoint} from 'Frontend/generated/endpoints';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {AnimationBase} from "Frontend/view";

@customElement('media-gallery-selector')
export class MediaGallerySelector extends AnimationBase {
    public static ON_SELECT_EVENT = 'on-select';
    public static ON_CANCEL_EVENT = 'on-cancel';

    @state()
    multiSelection: boolean = true;

    @state()
    showUpload: boolean = false;

    @state()
    showGallery: boolean = true;

    @state()
    filter: string = '';

    @state()
    mediaData: AppMedia[] = [];

    @state()
    selectedMediaData: AppMedia[] = [];

    loadingMedia = false;

    private maxFileSizeInMB = 2;
    private maxFileSizeInBytes = this.maxFileSizeInMB * 1024 * 1024;

    private pageSize = 30;
    private pageNo = 0;


    render() {
        return html`
            <vaadin-tabs @selected-changed="${this.selectedTabChanged}">
                <vaadin-tab>Media Gallery</vaadin-tab>
                <vaadin-tab>Upload</vaadin-tab>
            </vaadin-tabs>

            <div class="bg-base p-m m-m shadow-xs rounded-s ${this.showUpload ? '' : 'hidden'}">
                <h4>Upload files</h4>
                <p>Maximum file size: ${this.maxFileSizeInMB} MB</p>
                <vaadin-upload
                        .nodrop="${false}"
                        target="/media/upload"
                        .maxFileSize=${this.maxFileSizeInBytes}
                        accept="image/*"
                        @file-reject="${(event: UploadFileRejectEvent) => {
                            AppNotification.showError(event.detail.error);
                        }}"
                ></vaadin-upload>
            </div>

            <div class="${this.showGallery ? '' : 'hidden'} bg-base shadow-xs">
                <div class="top-bar p-l flex gap-m">
                    <vaadin-text-field
                            placeholder="Search"
                            class="flex-1"
                            @value-changed=${(evt: CustomEvent) => {
                                this.filter = evt.detail.value;
                                this.loadMediaDataPage().then();
                            }}
                            clear-button-visible
                    >
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-text-field>
                </div>
                <div class="flex gallery-container ${this.showGallery ? '' : 'hidden'}">
                    <div class="bg-base flex-1 items-center flex flex-col gap-m pb-l"
                         style="height: calc(100vh - 455px); overflow: auto">
                        <ul class="list-none flex flex-row flex-wrap gap-s px-l m-0">
                            ${this.mediaData && this.mediaData.length > 0
                                    ? this.mediaData.map(media => {

                                        let isSelectedMedia = this.selectedMediaData.includes(media);
                                        return html`
                                            <li
                                                    @click="${() => this.selectOrDeselectMedia(media)}"
                                                    class="${isSelectedMedia ? "border-primary" : "border-contrast-10 "} border-width-xl image-m flex border rounded-m cursor-pointer overflow-hidden"

                                            >
                                                ${media && media.mediaPath!.length > 0
                                                        ? html`<img class="w-full"
                                                                    src="${'app_uploads/media/' + media.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                                    alt="${media.name}"
                                                        />`
                                                        : html`<img class="w-full" src="/images/no-image.png"
                                                                    alt="${media.name}"/>`}
                                            </li>`;
                                    })
                                    : html``}

                        </ul>
                        <vaadin-button @click="${() => {
                            this.loadMediaDataPage().then();
                        }}">Load More</vaadin-button>
                    </div>
                </div>
            </div>
            <div class="flex justify-end pt-m gap-m">
                <vaadin-button
                        id="select-button"
                        theme="primary"
                        @click=${(evt: CustomEvent) => {
                            this.selectClicked();
                        }}
                >Select
                </vaadin-button
                >
                <vaadin-button
                        id="cancel-button"
                        theme="error"
                        @click=${(evt: CustomEvent) => {
                            this.dispatchEvent(new Event(MediaGallerySelector.ON_CANCEL_EVENT, {
                                bubbles: true,
                                cancelable: false
                            }));
                        }}
                >Cancel
                </vaadin-button
                >
            </div>
        `;
    }

    selectClicked() {
        this.dispatchEvent(
            new CustomEvent<AppMedia[]>(MediaGallerySelector.ON_SELECT_EVENT, {
                bubbles: true,
                cancelable: false,
                detail: this.selectedMediaData,
                composed: true,
            })
        );
    }

    async selectedMediaChanged(selectedId: string[]) {

    }

    async selectedTabChanged(e: CustomEvent) {
        this.showUpload = e.detail.value == 1;
        this.showGallery = e.detail.value == 0;
        if (this.showGallery) {
            this.pageNo = 0;
            await this.refreshMedia();
        }
    }

    async loadMediaDataPage() {
        if (this.loadingMedia) {
            return;
        }

        this.loadingMedia = true;
        let page: Pageable = {
            pageNumber: this.pageNo,
            pageSize: this.pageSize,
            sort: {
                orders: [],
            },
        };

        let result = await AppMediaEndpoint.listPageable(this.filter, page);
        let pageData: AppMedia[] = [...this.mediaData, ...result];
        if (this.pageNo == 0 && this.mediaData.length > 0) {
            this.pageNo++;
            this.loadingMedia = false;
            return;
        }

        this.mediaData = [...pageData];
        this.pageNo++;
        this.loadingMedia = false;
    }

    async refreshMedia() {
        let page: Pageable = {
            pageNumber: 0,
            pageSize: (this.pageSize * (this.pageNo > 0 ? this.pageNo : 1)),
            sort: {
                orders: [],
            },
        };

        this.mediaData = await AppMediaEndpoint.getPage(this.filter, page);
        if (this.selectedMediaData.length > 0) {
            let found = this.mediaData.filter((media) => {
                return this.selectedMediaData.includes(media);
            });

            found.push(...this.mediaData);
            this.mediaData = found;
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'h-full');
    }

    private selectOrDeselectMedia(media: AppMedia) {
        let isSelectedMedia = this.selectedMediaData.includes(media);
        if (this.multiSelection) {
            if (!isSelectedMedia) {
                this.selectedMediaData = [...this.selectedMediaData, media];
            } else {
                let tempList = [...this.selectedMediaData];
                tempList = tempList.filter((data) => {
                    return data.id !== media.id;
                })

                this.selectedMediaData = tempList;
            }
        } else {
            if (!isSelectedMedia) {
                this.selectedMediaData = [media];
            } else {
                this.selectedMediaData = [];
            }
        }
    }
}
