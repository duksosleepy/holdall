import '@vaadin/avatar';
import '@vaadin/vertical-layout';
import '@vaadin/button';
import {Grid, GridDataProvider, GridDataProviderCallback, GridDataProviderParams, GridItemModel} from '@vaadin/grid';
import {differenceInHours, differenceInMinutes} from 'date-fns';
import ProductReview from 'Frontend/generated/com/xor/holdall/data/model/product/reviews/ProductReview';
import ProductReviewsFilter from 'Frontend/generated/com/xor/holdall/data/service/product/reviews/ProductReviewsFilter';
import ApprovalStatus from 'Frontend/generated/com/xor/groundwork/domain/model/entities/ApprovalStatus';
import Pageable from 'Frontend/generated/dev/hilla/mappedtypes/Pageable';
import {AdminProductReviewsEndpoint, UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {appStore} from 'Frontend/stores/app-store';
import {CommonUIUtils} from 'Frontend/utils/common-ui-utils';
import {DateFormatter} from 'Frontend/utils/date-formatter';
import {View} from 'Frontend/view';
import {html, render} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {translate} from "lit-translate";

@customElement('product-reviews-view')
export class ProductReviewsView extends View {
    reviewStatusFiler: ApprovalStatus[] = [];
    @state()
    gridData: ProductReview[] = [];
    @state()
    reviewsCount: number[] = [];
    @query('#reviews-grid')
    reviewsGrid: any;
    isDelteAccess: boolean = false;
    @state()
    private statusFilters = [ApprovalStatus.PENDING_FOR_APPROVAL, ApprovalStatus.APPROVED, ApprovalStatus.REJECTED];

    render() {
        return html`
            <vaadin-tabs @selected-changed="${this.selectedChanged}">
                <vaadin-tab
                >${translate('productReview.pending-for-approval')} &nbsp;
                    <span theme="${CommonUIUtils.getThemeByApprovalStatus('badge', ApprovalStatus.PENDING_FOR_APPROVAL)}"
                    >${this.reviewsCount[0]}</span
                    >
                </vaadin-tab>
                <vaadin-tab
                >${translate('productReview.approved')} &nbsp;
                    <span theme="${CommonUIUtils.getThemeByApprovalStatus('badge', ApprovalStatus.APPROVED)}"
                    >${this.reviewsCount[1]}</span
                    ></vaadin-tab
                >
                <vaadin-tab
                >${translate('productReview.rejected')} &nbsp;
                    <span theme="${CommonUIUtils.getThemeByApprovalStatus('badge', ApprovalStatus.REJECTED)}"
                    >${this.reviewsCount[2]}</span
                    ></vaadin-tab
                >
                <vaadin-tab
                >${translate('productReview.all')} &nbsp;
                    <span theme="${CommonUIUtils.getThemeByApprovalStatus('badge', ApprovalStatus.PENDING_FOR_APPROVAL)}"
                    >${this.reviewsCount[3]}</span
                    ></vaadin-tab
                >
            </vaadin-tabs>
            <div class="flex flex-col">
                <div style="height: calc(100vh - 135px);">
                    <vaadin-grid .dataProvider=${this.dataProvider} class="h-full" id="reviews-grid" .pageSize=${5}>
                        <vaadin-grid-column
                                header=${translate('productReview.customer-details')}
                                .renderer="${this.nameRenderer}"
                                flex-grow="1"
                                auto-width
                        ></vaadin-grid-column>
                        <vaadin-grid-column
                                header=${translate('productReview.review')}
                                .renderer="${this.reviewRenderer}"
                                flex-grow="1"
                                width="200px"
                        ></vaadin-grid-column>
                        <vaadin-grid-column header=${translate('productReview.date')} .renderer="${this.dateRenderer}"></vaadin-grid-column>
                        <vaadin-grid-column header=${translate('productReview.status')} .renderer="${this.statusRenderer}"
                                            auto-width></vaadin-grid-column>
                        <vaadin-grid-column header=${translate('productReview.action')} .renderer="${this.actionRenderer}"
                                            auto-width></vaadin-grid-column>
                    </vaadin-grid>
                </div>
            </div>`;
    }

    async deleteReview(productReview: ProductReview) {
        await AdminProductReviewsEndpoint.delete(productReview.id!);
        this.refresGrid();
    }

    async rejectReview(productReview: ProductReview) {
        var result = await AdminProductReviewsEndpoint.rejectReview(productReview);
        if (result.result) {
            AppNotification.showSuccess('Review Updated');
            this.refresGrid();
        } else {
            AppNotification.showSuccess(result.message!);
        }
    }

    async approveReview(productReview: ProductReview) {
        var result = await AdminProductReviewsEndpoint.approveReview(productReview);
        if (result.result) {
            AppNotification.showSuccess('Review Updated');
            this.refresGrid();
        } else {
            AppNotification.showSuccess(result.message!);
        }
    }

    dataProvider: GridDataProvider<ProductReview> = async (
        params: GridDataProviderParams<ProductReview>,
        callback: GridDataProviderCallback<ProductReview>
    ) => {
        var reviewFilters: ProductReviewsFilter = {
            approvalStatus: this.reviewStatusFiler,
        };

        var page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        var gridData = await AdminProductReviewsEndpoint.listPageable(reviewFilters, page);
        var itemCount = await AdminProductReviewsEndpoint.count(reviewFilters);
        callback(gridData, itemCount);
    };

    selectedChanged(e: CustomEvent) {
        this.reviewStatusFiler = [];
        if (e.detail.value < 3) {
            this.reviewStatusFiler.push(this.statusFilters[+e.detail.value]);
        } else {
            this.reviewStatusFiler = [ApprovalStatus.APPROVED, ApprovalStatus.REJECTED, ApprovalStatus.PENDING_FOR_APPROVAL];
        }

        this.filterGrid();
    }

    async refreshCounts() {
        var orderCount = [];
        var reviewsFilters: ProductReviewsFilter = {
            approvalStatus: [ApprovalStatus.PENDING_FOR_APPROVAL],
        };
        orderCount.push(await AdminProductReviewsEndpoint.count(reviewsFilters));

        reviewsFilters.approvalStatus = [ApprovalStatus.APPROVED];
        orderCount.push(await AdminProductReviewsEndpoint.count(reviewsFilters));

        reviewsFilters.approvalStatus = [ApprovalStatus.REJECTED];
        orderCount.push(await AdminProductReviewsEndpoint.count(reviewsFilters));

        reviewsFilters.approvalStatus = [
            ApprovalStatus.PENDING_FOR_APPROVAL,
            ApprovalStatus.APPROVED,
            ApprovalStatus.REJECTED,
        ];

        orderCount.push(await AdminProductReviewsEndpoint.count(reviewsFilters));

        this.reviewsCount = orderCount;
    }

    async firstUpdated() {
        await this.refreshCounts();
    }

    filterGrid() {
        if (this.reviewsGrid) {
            (this.reviewsGrid as Grid).clearCache();
        }
    }

    refresGrid() {
        this.filterGrid();
        this.refreshCounts();
    }

    async connectedCallback() {
        super.connectedCallback();
        this.classList.add('h-full', 'w-full', 'flex', 'flex-col');
        this.isDelteAccess = appStore.isSystemAdmin || appStore.isEditor;
    }

    private actionRenderer = async (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductReview>) => {
        const productReview = model.item;
        if (!productReview || !productReview.approvalStatus) {
            render(html`<span>No action</span>`, root);
        }

        if (productReview.approvalStatus == ApprovalStatus.PENDING_FOR_APPROVAL && this.isDelteAccess) {
            var isApprover = false;

            productReview.approvals?.map((approvalData) => {
                if (approvalData?.approverUserId === appStore.currentUser.id) {
                    isApprover = true;
                }
            });

            if (isApprover) {
                render(
                    html`
                        <div class="flex gap-l">
                            <vaadin-button
                                    theme="tertiary-inline success"
                                    @click=${(evt: CustomEvent) => this.approveReview(productReview)}
                            >Approve
                            </vaadin-button
                            >
                            <vaadin-button
                                    theme="tertiary-inline error"
                                    @click=${(evt: CustomEvent) => this.rejectReview(productReview)}
                            >Rejct
                            </vaadin-button
                            >

                            <vaadin-button
                                    theme="tertiary-inline error"
                                    @click=${(evt: CustomEvent) => this.deleteReview(productReview)}
                            >Delete
                            </vaadin-button
                            >
                        </div>
                    `,
                    root
                );
            } else {
                render(html`<span></span>`, root);
            }
        } else {
            var updatedBy = '';
            var status = '';

            for (let index = 0; index < productReview.approvals!.length; index++) {
                var approvalData = productReview.approvals![index];
                if (approvalData && approvalData?.approvalStatus !== ApprovalStatus.PENDING_FOR_APPROVAL) {
                    status = approvalData.approvalStatus == ApprovalStatus.APPROVED ? 'Approved by ' : 'Rejected by';
                    var user = await UserInfoEndpoint.findUserById(approvalData.approverUserId!);
                    updatedBy = user.firstName + ' ' + user.lastName;
                }
            }

            if (this.isDelteAccess) {
                render(
                    html`
                        <div class="flex flex-col">
                            <span>${status + updatedBy}</span>
                            <div>
                                <vaadin-button theme="tertiary-inline"
                                               @click=${(evt: CustomEvent) => this.deleteReview(productReview)}
                                >Delete
                                </vaadin-button
                                >
                            </div>
                        </div>
                    `,
                    root
                );
            }
        }
    };

    private dateRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductReview>) => {
        const review = model.item;
        var difference = differenceInHours(Date.now(), DateFormatter.getDateFromStr(review.creationDate!)!);
        if (difference < 1) {
            var differenceInMins = differenceInMinutes(Date.now(), DateFormatter.getDateFromStr(review.creationDate!)!);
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
                    html`
                        <span>${DateFormatter.formatDate(DateFormatter.getDateFromStrNoTime(review.creationDate!))}</span>`,
                    root
                );
            }
        }
    };

    private nameRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductReview>) => {
        const review = model.item;
        render(
            html`
                <div class="flex gap-m">
                    <vaadin-avatar
                            theme="xlarge"
                            .name="${`${review.fromCustomer!.firstName} ${review.fromCustomer!.lastName}`}"
                    ></vaadin-avatar>

                    <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                        <span> ${review.fromCustomer!.firstName}&nbsp;${review.fromCustomer!.lastName} </span>
                        <span class="text-s text-secondary"> ${review.fromCustomer!.email} </span>
                        <span class="text-s text-secondary"> ${review.fromCustomer!.mobileNo} </span>
                    </vaadin-vertical-layout>
                </div>
            `,
            root
        );
    };

    private reviewRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductReview>) => {
        const review = model.item;
        render(
            html`
                <vaadin-vertical-layout style="line-height: var(--lumo-line-height-m);">
                    <span class="whitespace-normal"> ${review.review} </span>
                    <span class="text-s text-secondary whitespace-normal">
            For: ${review.forProduct.name} (${review.forProduct.sku})
          </span>
                </vaadin-vertical-layout>
            `,
            root
        );
    };

    private statusRenderer = (root: HTMLElement, _: HTMLElement, model: GridItemModel<ProductReview>) => {
        const productReview = model.item;
        render(
            html`
                <div class="flex flex-col">
                    <div>
            <span theme=${CommonUIUtils.getThemeByApprovalStatus('badge', productReview.approvalStatus)}
            >${productReview.approvalStatus}</span
            >
                    </div>
                </div>
            `,
            root
        );
    };
}
