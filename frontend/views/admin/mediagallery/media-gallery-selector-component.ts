import {customElement} from "lit/decorators";
import {html} from "lit";
import {AnimationBase} from "Frontend/view";
import {state} from "lit/decorators.js";
import AppMedia from "Frontend/generated/com/xor/holdall/data/model/media/AppMedia";
import '@vaadin/tooltip';
import '@vaadin/icon';
import '@vaadin/icons';
import '@vaadin/dialog';
import {dialogRenderer} from '@vaadin/dialog/lit.js';
import {DialogOpenedChangedEvent} from "@vaadin/dialog";
import "./media-gallery-selector";

@customElement('media-gallery-selector-component')
export class MediaGallerySelectorComponent extends AnimationBase {
    public static ON_VALUE_CHANGED = 'on-value-changed';

    public static MODE_SINGLE = "single";
    public static MODE_MULTI = "multi";

    @state()
    labelText = "";

    @state()
    mode = MediaGallerySelectorComponent.MODE_SINGLE;

    @state()
    selectedMediaData: AppMedia[] = [];

    @state()
    showMediaSelector = false;

    render() {
        return html`
            <div class="flex flex-col gap-m bg-base shadow-xs p-m">
                ${this.labelText && this.labelText.length > 0 ? html`<h6>${this.labelText}</h6>` : ''}
                <div class="flex flex-wrap gap-s">
                    ${this.selectedMediaData.map(media => {
                        return html`
                            <div
                                    class="relative justify-end image-s flex border border-width-m rounded-m border-contrast-30 overflow-hidden">
                                ${media && media.mediaPath!.length > 0
                                        ? html`<img class="w-full"
                                                    src="${'app_uploads/media/' + media.mediaPath!.replace(/^.*[\\\/]/, '')}"
                                                    alt="${media.name}"
                                        />`
                                        : html`<img class="w-full" src="/images/no-image.png" alt=""/>`}

                                <div class="h-m w-m absolute flex items-center justify-center bg-contrast-50 rounded-xs cursor-pointer"
                                     @click="${() => {
                                         this.removeSelectedMedia(media);
                                     }}">
                                    <vaadin-icon class="text-l" icon="lumo:cross"></vaadin-icon>
                                </div>
                            </div>`;
                    })}

                    ${this.selectedMediaData.length <= 0 || this.mode === MediaGallerySelectorComponent.MODE_MULTI ?
                            html`
                                <div id="new-image-select"
                                     class="border-dashed border-width-m image-s flex items-center justify-center border rounded-m border-contrast-30 cursor-pointer"
                                     @click="${(evt: CustomEvent) => {
                                         this.openMediaSelector();
                                     }}">
                                    <vaadin-icon class="text-xl" icon="lumo:plus"></vaadin-icon>
                                </div>
                                <vaadin-tooltip for="new-image-select" text="Click to add/select media from gallery"
                                                position="top-start"></vaadin-tooltip>
                            ` : ''}
                </div>
            </div>

            <vaadin-dialog
                    .opened="${this.showMediaSelector}"
                    @opened-changed="${(event: DialogOpenedChangedEvent) => {
                        this.showMediaSelector = event.detail.value;
                    }}"
                    ${dialogRenderer(this.renderDialog, [this.mode, this.selectedMediaData])}
            ></vaadin-dialog>
        `;
    }

    private renderDialog = () => html`
        <media-gallery-selector
                .multiSelection="${this.mode === MediaGallerySelectorComponent.MODE_MULTI}"
                .selectedMediaData="${this.selectedMediaData}"
                @on-select="${(evt: CustomEvent<AppMedia[]>) => {
                    this.mediaSelected(evt.detail);
                    this.showMediaSelector = false;
                }}"
                @on-cancel="${() => {
                    this.showMediaSelector = false;
                }}"
        ></media-gallery-selector>`;

    private openMediaSelector() {
        this.showMediaSelector = true;
    }

    private mediaSelected(detail: AppMedia[]) {
        this.selectedMediaData = detail;
        this.dispatchEvent(
            new CustomEvent<AppMedia[]>(MediaGallerySelectorComponent.ON_VALUE_CHANGED, {
                bubbles: true,
                cancelable: false,
                detail: this.selectedMediaData,
                composed: true,
            })
        );
    }

    private removeSelectedMedia(media: AppMedia) {
        if (!media || this.selectedMediaData.length <= 0 || !this.selectedMediaData.includes(media)) {
            return;
        }

        let updated = this.selectedMediaData.filter(selected => {
            return selected.id !== media.id;
        })

        this.selectedMediaData = [...updated];

        this.dispatchEvent(
            new CustomEvent<AppMedia[]>(MediaGallerySelectorComponent.ON_VALUE_CHANGED, {
                bubbles: true,
                cancelable: false,
                detail: this.selectedMediaData,
                composed: true,
            })
        );
    }
}