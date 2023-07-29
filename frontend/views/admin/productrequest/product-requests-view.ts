import '@vaadin/avatar';
import '@vaadin/button';
import '@vaadin/dialog';
import {Grid, GridDataProvider, GridDataProviderCallback, GridDataProviderParams, GridItemModel} from '@vaadin/grid';
import '@vaadin/vertical-layout';
import {differenceInHours, differenceInMinutes} from 'date-fns';
import ProductRequest from 'Frontend/generated/com/xor/holdall/data/model/productrequest/ProductRequest';
import Pageable from 'Frontend/generated/dev/hilla/mappedtypes/Pageable';
import {ProductRequestEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {guard} from 'lit/directives/guard.js';

@customElement('product-requests-view')
export class ProductRequestView extends View {
  @state()
  gridData: ProductRequest[] = [];

  @state()
  requestsCount: number = 0;

  @query('#requests-grid')
  requestsGrid: any;

  isDelteAccess: boolean = false;
  filter = '';

  @state()
  private requestDisplayDiag = false;

  @state()
  private currentRequest: ProductRequest | undefined = undefined;

  render() {
    return html` <div class="flex flex-col">
        <div class="top-bar p-l bg-base flex gap-l">
          <vaadin-text-field
            placeholder="Search"
            class="flex-1"
            @value-changed=${(evt: CustomEvent) => {
              this.filter = evt.detail.value;
              this.filterGrid();
            }}
            clear-button-visible
          >
            <vaadin-icon slot="prefix" icon="vaadin:search"></vaadin-icon>
          </vaadin-text-field>
        </div>
        <div style="height: calc(100vh - 184px);">
          <vaadin-grid
            .dataProvider=${this.dataProvider}
            class="h-full"
            id="requests-grid"
            .pageSize=${10}
            @active-item-changed="${(evt: CustomEvent) => {
              this.showRequstDetails(evt.detail.value);
            }}"
            theme="cursor-pointer"
          >
            <vaadin-grid-column
              header="Customer Details"
              .renderer="${this.nameRenderer}"
              flex-grow="1"
              auto-width
            ></vaadin-grid-column>
            <vaadin-grid-column header="Role" .renderer="${this.roleRenderer}"></vaadin-grid-column>
            <vaadin-grid-column header="Date" .renderer="${this.dateRenderer}"></vaadin-grid-column>
            <vaadin-grid-column
              header="Product Name"
              .renderer="${this.productNameRenderer}"
              flex-grow="1"
              width="200px"
            ></vaadin-grid-column>
            <vaadin-grid-column
              header="Product Description"
              .renderer="${this.productDescRenderer}"
              flex-grow="1"
              width="200px"
            ></vaadin-grid-column>
            <vaadin-grid-column
              header="Expected Price"
              .renderer="${this.expectedPriceRenderer}"
              flex-grow="1"
              width="200px"
            ></vaadin-grid-column>
            <vaadin-grid-column header="Image" .renderer="${this.productImgRenderer}"></vaadin-grid-column>
            <vaadin-grid-column header="Actions" .renderer="${this.actionsRenderer}"></vaadin-grid-column>
          </vaadin-grid>
        </div>
      </div>
      <vaadin-dialog
        header-title="New employee"
        .opened="${this.requestDisplayDiag}"
        @opened-changed="${(e: CustomEvent) => (this.requestDisplayDiag = e.detail.value)}"
        .footerRenderer="${guard([], () => (root: HTMLElement) => {
          render(this.footerLayout, root);
        })}"
        .renderer="${guard([this.currentRequest], () => (root: HTMLElement) => {
          render(this.getdialogLayout(), root);
        })}"
      ></vaadin-dialog>`;
  }

  showRequstDetails(value: any) {
    if (!value) {
      return;
    }

    this.currentRequest = value as ProductRequest;
    this.requestDisplayDiag = true;
  }

  getdialogLayout() {
    return html`
      ${this.currentRequest
        ? html`<div class="flex flex-col gap-xs" style="align-items: stretch; width: 18rem; max-width: 100%;">
            <h3 class="m-0">
              From: ${this.currentRequest.createdBy?.firstName + ' ' + this.currentRequest.createdBy?.lastName}
            </h3>
            <span> Name: ${this.currentRequest.productName}</span>
            <span> Expected: ${CommonUIUtils.formatToCurrency(this.currentRequest.expectedPrice!)}</span>
            <span> Description: ${this.currentRequest.productDescription}</span>
            <img
              src="${'/app_uploads/product-request/' + this.currentRequest.imagePath!.replace(/^.*[\\\/]/, '')}"
              alt=""
              style="max-width:300px"
            />
          </div>`
        : html`<h4>No request</h4>`}
    `;
  }

  footerLayout = html` <vaadin-button @click="${() => (this.requestDisplayDiag = false)}"> Cancel </vaadin-button> `;

  private dateRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductRequest>) => {
    const request = model.item;
    var difference = differenceInHours(Date.now(), DateFormatter.getDateFromStr(request.creationDate!)!);
    if (difference < 1) {
      var differenceInMins = differenceInMinutes(Date.now(), DateFormatter.getDateFromStr(request.creationDate!)!);
      if (differenceInMins < 0) {
        render(html`<span>Few Seconds ago</span>`, root);
      } else {
        render(html`<span>${differenceInMins} mins ago</span>`, root);
      }
    } else {
      if (difference < 24) {
        render(html`<span>${difference} hours ago</span>`, root);
      } else {
        render(
          html`<span>${DateFormatter.formatDate(DateFormatter.getDateFromStrNoTime(request.creationDate!))}</span>`,
          root
        );
      }
    }
  };

  private nameRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductRequest>) => {
    const request = model.item;
    render(
      html`
        <div class="flex gap-m">
          <vaadin-avatar
            theme="xlarge"
            .name="${`${request.createdBy!.firstName} ${request.createdBy!.lastName}`}"
          ></vaadin-avatar>

          <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
            <span> ${request.createdBy!.firstName}&nbsp;${request.createdBy!.lastName} </span>
            <span class="text-s text-secondary"> ${request.createdBy!.username} </span>
            <span class="text-s text-secondary"> ${request.createdBy!.mobileNo} </span>
          </vaadin-vertical-layout>
        </div>
      `,
      root
    );
  };

  private roleRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductRequest>) => {
    const request = model.item;
    render(
      html`
        <div class="flex gap-m">
          <span>${CommonUIUtils.parseUserRoles(request.createdBy!)} </span>
        </div>
      `,
      root
    );
  };

  private productNameRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductRequest>) => {
    const request = model.item;
    render(
      html`
        <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
          <span class="whitespace-normal"> ${request.productName} </span>
        </vaadin-vertical-layout>
      `,
      root
    );
  };

  private productDescRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductRequest>) => {
    const request = model.item;
    render(
      html`
        <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
          <span class="whitespace-normal">
            ${request.productDescription!.substring(0, Math.min(200, request.productDescription!.length))}
          </span>
        </vaadin-vertical-layout>
      `,
      root
    );
  };

  private expectedPriceRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductRequest>) => {
    const request = model.item;
    render(
      html` <span class="whitespace-normal"> ${CommonUIUtils.formatToCurrency(request.expectedPrice!)} </span> `,
      root
    );
  };

  private productImgRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductRequest>) => {
    const request = model.item;
    render(
      html`
        <div class="flex gap-m">
          ${request.imagePath
            ? html`<vaadin-avatar
                theme="xlarge"
                .name="${`${request.productName}`}"
                .img="${'/app_uploads/product-request/' + request.imagePath!.replace(/^.*[\\\/]/, '')}"
                @click="${(evt: CustomEvent) => {}}"
              ></vaadin-avatar>`
            : html`<vaadin-avatar theme="xlarge" .name="${`Not Available`}"></vaadin-avatar>`}
        </div>
      `,
      root
    );
  };

  private actionsRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductRequest>) => {
    const request = model.item;
    render(
      html`
        <div class="flex gap-m">
          <vaadin-button theme="tertiary-inline error" @click=${(evt: CustomEvent) => this.deleteRequest(request)}
            >Delete</vaadin-button
          >
        </div>
      `,
      root
    );
  };

  async deleteRequest(request: ProductRequest) {
    await ProductRequestEndpoint.delete(request.id!);
    AppNotification.showSuccess('Product request succesfully deleted');
    this.refresGrid();
  }

  dataProvider: GridDataProvider<ProductRequest> = async (
    params: GridDataProviderParams<ProductRequest>,
    callback: GridDataProviderCallback<ProductRequest>
  ) => {
    var page: Pageable = {
      pageNumber: params.page,
      pageSize: params.pageSize,
      sort: {
        orders: [],
      },
    };

    var gridData = await ProductRequestEndpoint.listPageable(this.filter, page);
    var itemCount = await ProductRequestEndpoint.count(this.filter);
    this.requestsCount = itemCount;
    callback(gridData, itemCount);
  };

  filterGrid() {
    if (this.requestsGrid) {
      (this.requestsGrid as Grid).clearCache();
    }
  }

  refresGrid() {
    this.filterGrid();
  }

  async connectedCallback() {
    super.connectedCallback();
    this.classList.add('h-full', 'w-full', 'flex', 'flex-col');
    this.isDelteAccess = appStore.isSystemAdmin || appStore.isEditor;
  }
}
