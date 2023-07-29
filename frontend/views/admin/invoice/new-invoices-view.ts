import {customElement, query, state} from "lit/decorators.js";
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
import {Tabs, TabsSelectedChangedEvent} from "@vaadin/tabs";

interface InvoiceEditorData {
    id: string,
    title: string
}

@customElement('new-sales-invoices')
export class NewCounterSalesInvoiceView extends View {

    @state()
    tabsData: InvoiceEditorData[] = [];

    @state()
    editorsData: InvoiceEditorData[] = [];

    @state()
    private closeConfirmOpened: boolean = false;

    @query("#editor-tabs")
    private tabs: any;

    @state()
    private visibleIndex: number = -1;

    currentEditor: InvoiceEditorData | undefined = undefined;

    protected render() {
        return html`
            <div class="flex gap-s border-b border-contrast-30 items-center pr-m">
                <vaadin-tabs id="editor-tabs" theme="small" class="flex-1"
                             @selected-changed="${(evt: TabsSelectedChangedEvent) => {
                                 this.visibleIndex = evt.detail.value;
                             }}">
                    ${this.tabsData.length > 0 ? this.tabsData.map(editorData => {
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
                <vaadin-button slot="suffix" theme="icon" aria-label="Add tab" @click="${() => this.addEditor()}">
                    <vaadin-icon icon="vaadin:plus"></vaadin-icon>
                    <vaadin-tooltip slot="tooltip" text="Add Invoice"></vaadin-tooltip>
                </vaadin-button>
            </div>

            ${this.editorsData.length > 0 ? this.editorsData.map(editorData => {
                let showTab = this.visibleIndex >= 0 && this.tabsData[this.visibleIndex].id === editorData.id;
                return html`
                    <div id="${editorData.id}"
                         class="px-m py-s ${showTab ? '' : 'hidden'}">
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
        let tabId = CommonUIUtils.generateUniqueID();
        this.tabsData = [...this.tabsData, {
            id: tabId,
            title: "Invoice - " + (this.tabsData.length + 1)
        }];

        this.editorsData = [...this.editorsData, {
            id: tabId,
            title: "Invoice - " + (this.editorsData.length + 1)
        }];
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('w-full', 'flex', 'flex-col', 'bg-base');
        if (this.tabsData.length <= 0) {
            this.addEditor();
        }
    }

    private closeEditor(editorData: InvoiceEditorData) {
        let indexRemoved = -1;
        let newEditors = [...this.tabsData.filter((value, index) => {
            indexRemoved = index;
            return value.id !== editorData.id;
        })];

        newEditors.map((editor, index) => {
            editor.title = "Invoice - " + (index + 1);
        });

        this.tabsData = [...newEditors];
        if (this.tabsData.length < 1) {
            this.tabsData = [];
            this.addEditor();
        } else if (indexRemoved > 0) {
            if (this.tabs) {
                let tabs = this.tabs as Tabs;
                let newSelected = indexRemoved - 1;
                newSelected = newSelected < 0 ? 0 : newSelected;

                tabs.selected = newSelected;
            }
        }
        this.currentEditor = undefined;
    }
}