import {css, html, LitElement} from "lit";
import {customElement, property} from "lit/decorators.js";

import "@vaadin/vaadin-icons/vaadin-icons";

@customElement("image-quick-view-component")
export class ImageQuickViewComponent extends LitElement {
  @property({
    type: String,
    reflect: true,
  })
  status = "show";

  @property({
    type: String,
    reflect: true,
  })
  type = "rounded";

  @property({
    type: String,
    reflect: true,
  })
  imagePath = "/images/empty_user.png";

  render() {
    return html`<div
      id="container"
      on-click="componentClicked"
      status="${this.status}"
    >
      <img
        id="image-component"
        src="${this.imagePath}"
        alt="Avatar"
        class="image"
      />
      <div id="overlay">
        <div class="text">
          <iron-icon icon="vaadin:eye"></iron-icon>
        </div>
      </div>
    </div>`;
  }

  static get styles() {
    return css`
      #container {
        position: relative;
        max-width: 200px;
        max-height: 200px;
      }

      .image {
        display: block;
        width: 100%;
        height: auto;
      }

      #container span {
        display: none;
      }

      #overlay {
        position: absolute;
        top: 0;
        bottom: 0;
        left: 0;
        right: 0;
        height: 100%;
        width: 100%;
        opacity: 0;
        transition: 0.5s ease;
        background-color: rgba(0, 0, 0, 0.3);
      }

      :host([status="show"]) #container:hover #overlay {
        opacity: 1;
      }

      :host([type="flat"]) #container img,
      :host([type="flat"]) #container #overlay {
        border-radius: 0px;
      }

      :host([type="rounded"]) #container img,
      :host([type="rounded"]) #container #overlay {
        border-radius: 50%;
      }

      .text {
        color: white;
        position: absolute;
        top: 50%;
        left: 50%;
        -webkit-transform: translate(-50%, -50%);
        -ms-transform: translate(-50%, -50%);
        transform: translate(-50%, -50%);
        text-align: center;
      }
    `;
  }
}
