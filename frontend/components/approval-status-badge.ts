import "@vaadin/icons";
import ApprovalStatus from "Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus";
import {css, html, LitElement} from "lit";
import {customElement, property} from "lit/decorators.js";

@customElement("approval-status-badge")
export class ApprovalStatusBadge extends LitElement {
  @property({
    type: String,
    reflect: true,
    converter: {
      fromAttribute(value: string) {
        return value.toLowerCase();
      },
    },
  })
  status = "";

  @property({
    type: String,
    reflect: true,
  })
  text = "";

  render() {
    return html`
      <div id="wrapper">
        <iron-icon icon="vaadin:check"></iron-icon>
        ${this.text && this.text.length > 0
          ? html`<span>${this.text}</span>`
          : html`<span>${this.getContentFromStatus(this.status)}</span>`}
      </div>
    `;
  }

  getContentFromStatus(input: String): String {
    let result = input.toUpperCase();
    if (ApprovalStatus.ACTIVE.toLowerCase() == input.toLocaleLowerCase()) {
      result = "Active";
    } else if (
      ApprovalStatus.APPROVED.toLowerCase() == input.toLocaleLowerCase()
    ) {
      result = "Approved";
    } else if (
      ApprovalStatus.DELETED.toLowerCase() == input.toLocaleLowerCase()
    ) {
      result = "Deleted";
    } else if (
      ApprovalStatus.INACTIVE.toLowerCase() == input.toLocaleLowerCase()
    ) {
      result = "Inactive";
    } else if (
      ApprovalStatus.REJECTED.toLowerCase() == input.toLocaleLowerCase()
    ) {
      result = "Rejected";
    } else if (
      ApprovalStatus.PENDING_FOR_APPROVAL.toLowerCase() ==
      input.toLocaleLowerCase()
    ) {
      result = "Waiting For Approval";
    }

    return result;
  }

  static get styles() {
    return css`
      #wrapper {
        display: inline-block;
        border-radius: var(--lumo-border-radius);
        background: var(--lumo-shade-10pct);
        color: var(--lumo-secondary-text-color);
        padding: 2px 10px;
        font-size: var(--lumo-font-size-xs);
        text-transform: capitalize;
        cursor: pointer;
      }
      :host([status="approved"]) #wrapper,
      :host([status="active"]) #wrapper {
        color: #fff;
        background: #28a745;
      }

      :host([status="waiting_for_approval"]) #wrapper,
      :host([status="pending_for_approval"]) #wrapper,
      :host([status="pending"]) #wrapper {
        color: #000;
        background: #ffc107;
      }
      :host([status="rejected"]) #wrapper {
        color: #fff;
        background: #dc3545;
      }
      :host([status="approved"]) #wrapper,
      :host([status="active"]) #wrapper {
        padding-top: 0px;
        padding-bottom: 0px;
      }
      :host(:not([status="approved"])) #wrapper iron-icon {
        display: none;
      }
      :host([small]) #wrapper {
        padding: 0 5px;
      }
      iron-icon {
        --iron-icon-width: 12px;
      }
      :host([small]) iron-icon {
        --iron-icon-width: 8px;
      }
    `;
  }
}
