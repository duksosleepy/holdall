import {RadioGroupValueChangedEvent} from '@vaadin/radio-group';
import '@vaadin/tabs';
import '@vaadin/upload';
import {UploadFileRejectEvent} from '@vaadin/upload';
import AppMedia from 'Frontend/generated/com/xor/holdall/data/model/media/AppMedia';
import Pageable from 'Frontend/generated/dev/hilla/mappedtypes/Pageable';
import {AppMediaEndpoint} from 'Frontend/generated/endpoints';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {css, html, LitElement} from 'lit';
import {customElement, property, state} from 'lit/decorators.js';

@customElement('gallery-single-selection')
export class GalleryView extends LitElement {
    public static ON_SELECT_EVENT = 'on-select';
    public static ON_CANCEL_EVENT = 'on-cancel';

    @state()
    serverSide: boolean = true;

    @state()
    showUpload: boolean = false;

    @state()
    showGallery: boolean = true;

    @state()
    filter: string = '';

    @state()
    mediaData: AppMedia[] = [];

    @state()
    selectedMediaData: AppMedia | undefined = undefined;

    @property({
        reflect: true,
    })
    selectedId: any = -1;

    @state()
    userSelectedId: number = -1;

    $server: any;

    private maxFileSizeInMB = 2;
    private maxFileSizeInBytes = this.maxFileSizeInMB * 1024 * 1024;

    private noOfPages = 0;
    private pageSize = 2000;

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

            <div class="${this.showGallery ? '' : 'hidden'}">
                <div class="top-bar p-l bg-base flex gap-l shadow-xs">
                    <vaadin-text-field
                            placeholder="Search"
                            class="flex-1"
                            @value-changed=${(evt: CustomEvent) => {
                                this.filter = evt.detail.value;
                                this.loadMediaData(0).then();
                            }}
                            clear-button-visible
                    >
                        <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
                    </vaadin-text-field>
                </div>
                <div class="flex gallery-container ${this.showGallery ? '' : 'hidden'}">
                    <div class="bg-base m-m shadow-xs rounded-s px-s flex-1"
                         style="height: calc(100vh - 455px); overflow: auto">
                        ${this.mediaData && this.mediaData.length > 0
                                ? html`
                                    <vaadin-radio-group
                                            id="app-media-radio-group"
                                            theme="app-media-items-group"
                                            class="relative mb-m flex-1"
                                            @value-changed=${(evt: RadioGroupValueChangedEvent) => this.selectedMediaChanged(+evt.detail.value)}
                                    >
                                        ${this.mediaData.map((appMedia) => {
                                            if (this.selectedId && +this.selectedId === appMedia.id) {
                                                return html`
                                                    <vaadin-radio-button theme="app-media" value="${appMedia?.id!}"
                                                                         checked>
                                                        <div slot="label" class="app-media-container">
                                                            <img
                                                                    class="app-media-image"
                                                                    src="${'app_uploads/media/' + appMedia.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                                    alt=""
                                                            /></div
                                                        >
                                                    </vaadin-radio-button>`;
                                            }

                                            return html`
                                                <vaadin-radio-button theme="app-media" value="${appMedia?.id!}">
                                                    <div slot="label" class="app-media-container">
                                                        <img
                                                                class="app-media-image"
                                                                src="${'app_uploads/media/' + appMedia.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                                alt=""
                                                        />
                                                    </div>
                                                </vaadin-radio-button>`;
                                        })}
                                    </vaadin-radio-group>`
                                : html``}
                    </div>
                </div>
                <div class="flex justify-end">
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
                                this.dispatchEvent(new Event(GalleryView.ON_CANCEL_EVENT, {
                                    bubbles: true,
                                    cancelable: false
                                }));
                            }}
                    >Cancel
                    </vaadin-button
                    >
                </div>
            </div>
        `;
    }

    selectClicked() {
        this.dispatchEvent(
            new CustomEvent<number>(GalleryView.ON_SELECT_EVENT, {
                bubbles: true,
                cancelable: false,
                detail: this.selectedId,
                composed: true,
            })
        );

        if (this.serverSide) {
            this.$server.imageSelected(this.userSelectedId);
        }
    }

    async selectedMediaChanged(selectedId: number) {
        this.userSelectedId = selectedId;
    }

    async selectedTabChanged(e: CustomEvent) {
        this.showUpload = e.detail.value == 1;
        this.showGallery = e.detail.value == 0;
        if (this.showGallery) {
            await this.loadMediaData(0);
        }
    }

    async loadMediaData(pageNo: number) {
        let page: Pageable = {
            pageNumber: pageNo,
            pageSize: this.pageSize,
            sort: {
                orders: [],
            },
        };

        this.mediaData = await AppMediaEndpoint.listPageable(this.filter, page);
        if (this.selectedId > 0) {
            var found = this.mediaData.filter((media, index) => {
                return this.selectedId === media.id;
            });

            found.push(...this.mediaData);
            this.mediaData = found;
        }
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'h-full');
        await this.loadMediaData(0);
    }

    static styles = css`
      .app-media-image {
        max-width: 154px;
        max-height: 190px;
      }

      .hidden {
        display: none;
      }
    `;
}
