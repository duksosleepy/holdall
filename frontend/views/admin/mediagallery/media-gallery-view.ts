import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import '@vaadin/tabs';
import '@vaadin/upload';
import {UploadFileRejectEvent} from '@vaadin/upload';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {AppMediaEndpoint} from 'Frontend/generated/endpoints';
import Pageable from 'Frontend/generated/dev/hilla/mappedtypes/Pageable';
import AppMedia from 'Frontend/generated/com/xor/holdall/data/model/media/AppMedia';
import {RadioGroupValueChangedEvent} from '@vaadin/radio-group';

@customElement('gallery-view')
export class GalleryView extends AnimationBase {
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

      ${this.showUpload
        ? html`<div class="bg-base p-m m-m shadow-xs rounded-s">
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
          </div>`
        : this.showGallery
        ? html`<div class="top-bar p-l bg-base flex gap-l shadow-xs">
              <vaadin-text-field
                placeholder="Search"
                class="flex-1"
                @value-changed=${(evt: CustomEvent) => {
                  this.filter = evt.detail.value;
                  this.loadMediaData(0);
                }}
                clear-button-visible
              >
                <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
              </vaadin-text-field>
            </div>
            <div class="flex gallery-container">
              <div
                class="bg-base m-m shadow-xs rounded-s px-s flex-1"
                style="height: calc(100vh - 255px); overflow: auto"
              >
                ${this.mediaData && this.mediaData.length > 0
                  ? html`<vaadin-radio-group
                      theme="app-media-items-group"
                      class="relative mb-m flex-1"
                      @value-changed=${(evt: RadioGroupValueChangedEvent) =>
                        this.selectedMediaChanged(+evt.detail.value)}
                    >
                      ${this.mediaData.map((appMedia) => {
                        return html` <vaadin-radio-button theme="app-media" value="${appMedia?.id!}">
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
              <div class="bg-base m-m shadow-xs rounded-s p-l flex flex-col w-xxl">
                <h4>Media Details</h4>
                ${this.selectedMediaData
                  ? html`<img
                        class="app-media-image-desc"
                        src="${'app_uploads/media/' + this.selectedMediaData.mediaPath!.replace(/^.*[\\\/]/, '')}"
                        alt=""
                      />
                      <div class="app-media-details flex flex-col">
                        <div class="flex-1">
                          <h5 class="pb-xs whitespace-normal" style="overflow-wrap: break-word;">
                            Name: <span>${this.selectedMediaData.name}</span>
                          </h5>
                          <h5 class="pb-xs whitespace-normal" style="overflow-wrap: break-word;">
                            Alternate Text: <span>${this.selectedMediaData.alternateText}</span>
                          </h5>
                        </div>
                        <vaadin-button
                          theme="primary error"
                          @click="${(evt: CustomEvent) => this.deleteSelectedMedia()}"
                          >Delete Media</vaadin-button
                        >
                      </div>`
                  : html`<img class="" src="/images/no-image.png" alt="Placeholder Image" />`}
              </div>
            </div> `
        : html``}
    `;
  }

  async deleteSelectedMedia() {
    if (this.selectedMediaData) {
      await AppMediaEndpoint.delete(this.selectedMediaData?.id!);
      this.selectedMediaData = undefined;
      this.loadMediaData(0);
    }
  }

  async selectedMediaChanged(selectedId: number) {
    if (selectedId > 0) {
      this.selectedMediaData = await AppMediaEndpoint.get(selectedId);
    } else {
      this.selectedMediaData = undefined;
    }
  }

  selectedTabChanged(e: CustomEvent) {
    this.showUpload = e.detail.value == 1;
    this.showGallery = e.detail.value == 0;
    if (this.showGallery) {
      this.loadMediaData(0);
    }
  }

  async loadMediaData(pageNo: number) {
    var page: Pageable = {
      pageNumber: pageNo,
      pageSize: this.pageSize,
      sort: {
        orders: [],
      },
    };

    this.mediaData = await AppMediaEndpoint.listPageable(this.filter, page);
  }

  async connectedCallback() {
    super.connectedCallback();
    this.classList.add('w-full', 'h-full');
    this.loadMediaData(0);
  }
}
