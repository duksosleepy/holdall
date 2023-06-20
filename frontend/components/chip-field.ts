import {css, html, LitElement} from 'lit';
import {customElement, property} from 'lit/decorators.js';
import {TextFieldElement} from '@vaadin/vaadin-text-field/vaadin-text-field';
import {CommonUIUtils} from "Frontend/utils/common-ui-utils";

@customElement('chip-field')
export class ChipField extends LitElement {
    static styles = css`
      .chip {
        display: inline-block;
        padding: 4px 8px;
        margin: 4px;
        background-color: var(--lumo-primary-color-50pct);
        border-radius: 16px;
        color: var(--lumo-primary-contrast-color);
      }

      .chip span {
        margin-right: 4px;
      }

      .chip button {
        background: none;
        border: none;
        cursor: pointer;
        padding: 0;
        margin-left: 4px;
        color: var(--lumo-primary-contrast-color);
      }
    `;

    @property({type: Array}) value: string[] = [];

    render() {
        return html`
            <vaadin-text-field style="width: 100%"
                               @keydown=${this.handleKeyDown}
                               placeholder="Enter a text and press enter to add keyword"
            ></vaadin-text-field>
            <div>
                ${this.value.map(
                        (chip) => html`
                            <span class="chip">
              <span>${chip}</span>
              <button @click=${() => this.removeChip(chip)}>x</button>
            </span>
                        `
                )}
            </div>
        `;
    }

    private handleKeyDown(event: KeyboardEvent) {
        if (event.key === 'Enter') {
            event.preventDefault();
            const inputElement = event.target as TextFieldElement;
            const trimmedValue = inputElement.value.trim();
            this.addChip(trimmedValue);
        }
    }

    private addChip(chip: string) {
        if (chip !== '') {
            this.value = [...this.value, chip];
        }
        const inputElement = this.shadowRoot?.querySelector('vaadin-text-field');
        if (inputElement) {
            inputElement.value = '';
        }

        this.dispatchEvent(new CustomEvent<string[]>(CommonUIUtils.ON_CHANGED_EVENT,
            {
                bubbles: true,
                cancelable: false,
                detail: this.value
            }));
    }

    private removeChip(chip: string) {
        this.value = this.value.filter((c) => c !== chip);
        this.dispatchEvent(new CustomEvent<string[]>(CommonUIUtils.ON_CHANGED_EVENT,
            {
                bubbles: true,
                cancelable: false,
                detail: this.value
            }));
    }
}
