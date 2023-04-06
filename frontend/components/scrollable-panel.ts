import {css, html, LitElement} from "lit";
import {customElement, property} from "lit/decorators.js";

@customElement("scrollable-panel")
export class ScrollablePanel extends LitElement {
  @property({
    type: String,
    reflect: true,
  })
  panelTitle = "";

  render() {
    return html`<div id="wrapper">
      <div class="title">
        <h3>${this.panelTitle}</h3>
      </div>
      <div id="content">
        <slot></slot>
      </div>
    </div>`;
  }

  public appendContent(content: HTMLElement): void {
    let contentContainer = this.shadowRoot!.querySelector(
      "#content"
    )! as HTMLElement;
    contentContainer.appendChild(content);
  }

  public getContentContainer(): HTMLElement {
    return this.shadowRoot!.querySelector("#content")! as HTMLElement;
  }

  static get styles() {
    return css`
      #wrapper {
        display: flex;
        flex-direction: column;
        background: var(--lumo-base-color);
        background-image: linear-gradient(
          var(--lumo-tint-5pct),
          var(--lumo-tint-5pct)
        );
        /*box-shadow: 0 3px 5px var(--lumo-shade-10pct);*/
        box-shadow: 0 1px 2px -1px var(--lumo-shade-50pct);
        border-bottom: 1px solid var(--lumo-shade-10pct);
      }

      .title {
        display: flex;
        padding: var(--lumo-space-s);
        white-space: initial;
        background: #fff;
        color: var(--lumo-header-text-color);
        box-shadow: 0 1px 2px -1px var(--lumo-shade-50pct);
      }

      .title h3 {
        margin: 0px;
        margin-left: 10px;
      }

      #content {
        max-height: 250px;
        padding: 0px;
        align-items: center;
        justify-content: center;
        white-space: initial;
        text-align: center;
        margin-top: 1px;
        overflow: auto;
      }

      @media (min-width: 1024px) {
        #content {
          justify-content: left;
          text-align: left;
          align-items: flex-start;
        }
      }
    `;
  }
}
