import '@vaadin/dialog';
import '@vaadin/button';
import {html, LitElement, render} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';

@customElement('confirm-dialog')
export class ConfirmDialog extends LitElement {
  private static ON_CONFIRM_EVENT = 'on-confirm';
  private static ON_CANCEL_EVENT = 'on-cancel';

  @state()
  dialogOpened: boolean = false;

  @state()
  message: string = '';

  @state()
  confirmText: string = '';

  render() {
    return html`<vaadin-dialog
      aria-label="Confirm dialog"
      theme="no-padding"
      no-close-on-esc
      no-close-on-outside-click
      .opened="${this.dialogOpened}"
      @opened-changed="${(e: CustomEvent) => {
        this.dialogOpened = e.detail.value;
      }}"
      .renderer="${guard([], () => (root: HTMLElement) => {
        render(
          html`
            <vaadin-vertical-layout style="align-items: stretch; height: 100%;">
              <header
                class="draggable"
                style="border-bottom: 1px solid var(--lumo-contrast-10pct); padding: var(--lumo-space-m) var(--lumo-space-l);"
              >
                <h2 class="m-0" style="margin: 0; font-size: 1.5em; font-weight: bold;">${this.message}</h2>
              </header>
              <footer
                style="background-color: var(--lumo-contrast-5pct); padding: var(--lumo-space-s) var(--lumo-space-m); text-align: right;"
              >
                <vaadin-button
                  theme="tertiary"
                  style="margin-inline-end: var(--lumo-space-m);"
                  @click="${() => this.cancelled()}"
                >
                  Cancel
                </vaadin-button>
                <vaadin-button theme="primary" @click="${() => this.confirmed()}"> ${this.confirmText} </vaadin-button>
              </footer>
            </vaadin-vertical-layout>
          `,
          root
        );
      })}"
    ></vaadin-dialog>`;
  }

  cancelled() {
    this.dialogOpened = false;
    var evt = new Event(ConfirmDialog.ON_CANCEL_EVENT, { bubbles: true, cancelable: false });
    this.dispatchEvent(evt);
  }

  confirmed() {
    this.dialogOpened = false;
    var evt = new Event(ConfirmDialog.ON_CONFIRM_EVENT, { bubbles: true, cancelable: false });
    this.dispatchEvent(evt);
  }

  public static show(message: string, confirmText: string, onConfirm: () => any, onCancel: () => any) {
    var confirmDialog = new ConfirmDialog();
    document.appendChild(confirmDialog);

    confirmDialog.message = message;
    confirmDialog.confirmText = confirmText;
    confirmDialog.addEventListener(ConfirmDialog.ON_CONFIRM_EVENT, () => {
      document.removeChild(confirmDialog);
      onConfirm();
    });

    confirmDialog.addEventListener(ConfirmDialog.ON_CANCEL_EVENT, () => {
      document.removeChild(confirmDialog);
      onCancel();
    });

    confirmDialog.dialogOpened = true;
  }
}
