import {ComboBoxDataProvider} from "@vaadin/combo-box";
import Customer from "Frontend/generated/com/xor/holdall/data/model/user/customer/Customer";
import {
    ComboBoxDataProviderCallback,
    ComboBoxDataProviderParams
} from "@vaadin/combo-box/src/vaadin-combo-box-data-provider-mixin";
import Pageable from "Frontend/generated/dev/hilla/mappedtypes/Pageable";
import CustomerFilters from "Frontend/generated/com/xor/holdall/data/service/user/customer/CustomerFilters";
import {
    AdminSalesInvoiceEndpoint,
    CustomerEndpoint,
    PostalEndpoint,
    ProductEndpoint
} from "Frontend/generated/endpoints";
import ProductMinimalData from "Frontend/generated/com/xor/holdall/data/model/product/minimaldata/ProductMinimalData";
import PostalWard from "Frontend/generated/com/xor/holdall/data/model/postal/PostalWard";
import SalesInvoiceMinimalData
    from "Frontend/generated/com/xor/holdall/data/model/salesinvoice/SalesInvoiceMinimalData";

export class DataProviders {
    public static CUSTOMER_DATA_PROVIDER: ComboBoxDataProvider<Customer> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<Customer>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let filters = {} as CustomerFilters;
        filters.searchTerm = params.filter;

        let gridData = await CustomerEndpoint.listPageable(filters, page);
        let itemCount = await CustomerEndpoint.count(filters);
        callback(gridData, itemCount);
    };

    public static PRODUCT_MINIMAL_DATA_PROVIDER: ComboBoxDataProvider<ProductMinimalData> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<ProductMinimalData>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let productMinimalData = await ProductEndpoint.getMinProductsPaged(params.filter, page);
        let itemCount = await ProductEndpoint.countProductsPaged(params.filter);
        callback(productMinimalData, itemCount);
    };

    public static INVOICE_MINIMAL_DATA_PROVIDER: ComboBoxDataProvider<SalesInvoiceMinimalData> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<SalesInvoiceMinimalData>
    ) => {
        let filter: string = params.filter;
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await AdminSalesInvoiceEndpoint.listPageableMinData(filter, page);
        let itemCount = await AdminSalesInvoiceEndpoint.count(filter);
        callback(gridData, itemCount);
    };

    public static WARD_DATA_PROVIDER: ComboBoxDataProvider<PostalWard> = async (
        params: ComboBoxDataProviderParams,
        callback: ComboBoxDataProviderCallback<PostalWard>
    ) => {
        let page: Pageable = {
            pageNumber: params.page,
            pageSize: params.pageSize,
            sort: {
                orders: [],
            },
        };

        let gridData = await PostalEndpoint.getPostalWardsPaged(params.filter, page);
        let itemCount = await PostalEndpoint.countPostalWards(params.filter);
        callback(gridData, itemCount);
    };


}