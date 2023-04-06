import {Binder, field} from '@hilla/form';
import {FormLayoutResponsiveStep} from '@vaadin/form-layout';
import '@vaadin/password-field';
import {BeforeEnterObserver, PreventAndRedirectCommands, Router, RouterLocation} from '@vaadin/router';
import {UserInfoEndpoint} from 'Frontend/generated/endpoints';
import {AppNotification} from 'Frontend/utils/messages/show-notifications';
import {View} from 'Frontend/view';
import {html} from 'lit';
import {customElement, state} from 'lit/decorators.js';
import UpdatePasswordData from "Frontend/generated/com/xor/holdall/data/model/user/UpdatePasswordData";
import UpdatePasswordDataModel from "Frontend/generated/com/xor/holdall/data/model/user/UpdatePasswordDataModel";
import ForgotPasswordDetails from "Frontend/generated/com/xor/holdall/data/model/user/ForgotPasswordDetails";

@customElement('recover-password-view')
export class RecoverPasswordView extends View implements BeforeEnterObserver {
    childDataSaved() {
        throw new Error('Method not implemented.');
    }

    @state()
    errorMessage: string = '';

    enteredPassword: string = '';
    confirmPassword: string = '';

    private binder = new Binder<UpdatePasswordData, UpdatePasswordDataModel>(this, UpdatePasswordDataModel);
    userToken: string = '';
    forgotPasswordDetails: ForgotPasswordDetails | undefined = undefined;

    @state()
    private today = '';

    @state()
    private showChildInfo = false;

    private responsiveSteps: FormLayoutResponsiveStep[] = [
        {minWidth: 0, columns: 1},
        {minWidth: '500px', columns: 2},
    ];

    constructor() {
        super();
        this.setupBinder();
    }

    setupBinder() {
        this.binder.for(this.binder.model.password).addValidator({
            message: 'Please enter valid password',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });
        this.binder.for(this.binder.model.repeatPassword).addValidator({
            message: 'Please enter valid password',
            validate: async (value: string) => {
                return value ? value.length > 2 : false;
            },
            impliesRequired: true,
        });

        this.binder.addValidator({
            message: 'Passwords do not match',
            validate: (value: UpdatePasswordData) => {
                if (value.password != value.repeatPassword) {
                    return [{property: this.binder.model.repeatPassword}];
                }
                return [];
            },
            impliesRequired: true,
        });
    }

    render() {
        return html`
            <div class="bg-contrast-90 text-primary-contrast">
                <div class="container">
                    <div class="w-full p-l">
                        <h1 class="m-0 text-primary-contrast">Password Recovery</h1>
                    </div>
                </div>
            </div>
            <div class="flex w-full p-l">
                <div class="container flex-1">
                    ${this.errorMessage && this.errorMessage.length > 0
                            ? html`
                                <div class="p-l bg-error-10 border border-error-50 text-error flex-1 rounded-l">
                                    <span>${this.errorMessage}</span>
                                </div>`
                            : html`
                                <div class="p-l shadow-s flex flex-col">
                                    <vaadin-password-field
                                            label="Enter New Password"
                                            ${field(this.binder.model.password)}
                                    ></vaadin-password-field>
                                    <vaadin-password-field
                                            label="Confirm Password"
                                            ${field(this.binder.model.repeatPassword)}
                                    ></vaadin-password-field>
                                    <div class="mt-s">
                                        <vaadin-button theme="primary"
                                                       @click=${(_evt: CustomEvent) => this.updatePassword()}
                                        >Update Password
                                        </vaadin-button
                                        >
                                    </div>
                                </div>`
                    }
                </div>
            </div>
        `;
    }

    async updatePassword() {
        var validation = await this.binder.validate();
        if (validation.length > 0) {
            AppNotification.showError('Please correct errors', 4000);
            return;
        }

        const updateData = this.binder.value;
        updateData.token = this.userToken;

        var result = await UserInfoEndpoint.updatePassword(updateData);
        if (result.result) {
            AppNotification.showSuccess('Password successfully updated');
            this.clearForm();
            Router.go('/login-register/');
        } else {
            this.clearForm();
            AppNotification.showSuccess(result.message!);
            return;
        }
    }

    clearForm() {
        this.binder.clear();
    }

    async onBeforeEnter(_location: RouterLocation, _commands: PreventAndRedirectCommands, _router: Router) {
        this.userToken = _location.params.userToken.toString();
        var result = await UserInfoEndpoint.getRecoveryDetailsMail(this.userToken);
        console.log(result);

        if (!result.result) {
            this.errorMessage = result.message!;
            console.log(this.errorMessage);
        } else {
            this.forgotPasswordDetails = result.resultData;
        }
    }
}
