import {Binder} from "@hilla/form";
import Customer from "Frontend/generated/com/xor/holdall/data/model/user/customer/Customer";
import CustomerModel from "Frontend/generated/com/xor/holdall/data/model/user/customer/CustomerModel";
import {UserInfoEndpoint} from "Frontend/generated/endpoints";

export class BinderUtils {

    public static setupCustomerBinder(binder: Binder<Customer, CustomerModel>) {
        binder.for(binder.model.firstName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        binder.for(binder.model.firstName).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        binder.for(binder.model.lastName).addValidator({
            message: 'Please enter valid name',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        binder.for(binder.model.lastName).addValidator({
            message: 'Please enter address (=,<,> not allowed)',
            validate: async (value: string) => {
                var regex = /[=<>;`'~!@#$%^&*()-+=]/;
                const reg = new RegExp(regex);
                return value ? (value.length <= 0 ? true : !reg.test(value)) : true;
            },
            impliesRequired: true,
        });

        binder.for(binder.model.mobileNo).addValidator({
            message: 'Please enter valid contact no (max 14 digits)',
            validate: async (value: string) => {
                var regex = /^\d+$/;
                const reg = new RegExp(regex);
                return value ? reg.test(value) && value.length <= 14 : false;
            },
            impliesRequired: true,
        });

        binder.for(binder.model.mobileNo).addValidator({
            message: 'Oops, this mobile no is already used!! Sign in instead',
            validate: async (mobileNo: string) => {
                return await UserInfoEndpoint.isContactNoUnique(mobileNo, binder.value.id!);
            },
        });

        binder.for(binder.model.email).addValidator({
            message: 'Oops, this email id is already registered!! Sign in instead',
            validate: async (emailId: string) => {
                return await UserInfoEndpoint.isUserNameUnique(emailId, binder.value.id!);
            },
        });

    }
}