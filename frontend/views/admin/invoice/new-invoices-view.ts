import {customElement, state} from "lit/decorators.js";
import {View} from "Frontend/view";
import {html} from "lit";
import "@vaadin/tabsheet"
import "@vaadin/tabs"
import "@vaadin/icon"
import "@vaadin/icons"
import "@vaadin/confirm-dialog"
import "./new-sales-invoice-editor"
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";
import {ConfirmDialogOpenedChangedEvent} from "@vaadin/confirm-dialog";

interface InvoiceEditorData {
    id: string,
    title: string
}

@customElement('new-sales-invoices')
export class NewCounterSalesInvoiceView extends View {

    @state()
    editors: InvoiceEditorData[] = [];

    @state()
    private closeConfirmOpened: boolean = false;

    currentEditor: InvoiceEditorData | undefined = undefined;

    protected render() {
        return html`
            <vaadin-tabsheet theme="small bordered" class="flex-1 bg-base" id="editors-tab-sheet">
                <vaadin-button slot="suffix" theme="icon" aria-label="Add tab" @click="${() => this.addEditor()}">
                    <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                    <vaadin-tooltip slot="tooltip" text="Add Invoice"></vaadin-tooltip>
                </vaadin-button>
                <vaadin-tabs slot="tabs" id="editor-tabs">
                    ${this.editors.length > 0 ? this.editors.map(editorData => {
                        return html`
                            <vaadin-tab id="${editorData.id}">
                                <span>${editorData.title}</span>
                                <vaadin-button theme="tertiary error" class="ml-s"
                                               @click="${() => {
                                                   this.currentEditor = editorData;
                                                   this.closeConfirmOpened = true;
                                               }}">
                                    <vaadin-icon icon="lumo:cross" class="p-xs"></vaadin-icon>
                                    <vaadin-tooltip slot="tooltip" text="Close editor"></vaadin-tooltip>
                                </vaadin-button>
                            </vaadin-tab>`;
                    }) : html``}
                </vaadin-tabs>

                ${this.editors.length > 0 ? this.editors.map(editorData => {
                    return html`
                        <div tab="${editorData.id}">
                            <delivery-sales-invoice-editor
                                    @on-saved="${() => this.closeEditor(editorData)}"
                                    @on-invoice-no-changed="${(evt: CustomEvent) => {
                                        /*
                                                                                if (evt.detail) {
                                                                                    editorData.title = evt.detail;
                                                                                }
                                        */
                                    }}"
                            ></delivery-sales-invoice-editor>
                        </div>`;
                }) : html``}
            </vaadin-tabsheet>

            <vaadin-confirm-dialog
                    header='Are you sure you want to close this tab?'
                    cancel
                    confirm-text="Close"
                    confirm-theme="error primary"
                    .opened="${this.closeConfirmOpened}"
                    @opened-changed="${(evt: ConfirmDialogOpenedChangedEvent) => this.closeConfirmOpened = evt.detail.value}"
                    @cancel="${() => {
                        this.currentEditor = undefined;
                    }}"
                    @confirm="${() => {
                        this.closeEditor(this.currentEditor!);
                    }}"
            >
                Are you sure you want to permanently delete this item?
            </vaadin-confirm-dialog>
        `;
    }

    addEditor() {
        this.editors = [...this.editors, {
            id: CommonUIUtils.generateUniqueID(),
            title: "Invoice - " + (this.editors.length + 1)
        }]
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'gap-m', 'p-m');
        if (this.editors.length <= 0) {
            this.addEditor();
        }
    }

    private closeEditor(editorData: InvoiceEditorData) {
        let newEditors = [...this.editors.filter(value => {
            return value.id !== editorData.id;
        })];

        newEditors.map((editor, index) => {
            editor.title = "Invoice - " + (index + 1);
        });

        this.editors = [...newEditors];
        if (this.editors.length < 1) {
            this.editors = [];
            this.addEditor();
        }
    }
}