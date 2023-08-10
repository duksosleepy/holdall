import {AnimationBase} from 'Frontend/view';
import {html, PropertyValues} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import 'swiper/css';
import 'swiper/css/navigation';
import 'swiper/css/pagination';
import '@vaadin/message-input';
import '@vaadin/message-list';
import type {MessageInputSubmitEvent} from '@vaadin/message-input';
import type {MessageListItem} from '@vaadin/message-list';
import {appStore} from "Frontend/stores/app-store";
import {isLoggedIn} from "Frontend/login/auth";
import {FAQEndpoint} from "Frontend/generated/endpoints";
import {afterNextRender} from "@polymer/polymer/lib/utils/render-status";

@customElement('chat-component')
export class ChatComponent extends AnimationBase {

    @state()
    crumbText = '';

    @state()
    private showChat = false;

    @state()
    private firstLoad = true;

    @state()
    private items: MessageListItem[] = [];

    @query("#message-container")
    messageContainer: any | HTMLElement;

    private botName = "Holdall Bot";
    private botAbbr = "FB";
    private botColorIndex = 5;

    render() {

        return html`

            ${!this.firstLoad ? html`
                <div class="chat-container bg-base flex flex-col border-r border-contrast-30 w-35 w-xs-90 fixed min-h-100vh shadow-s ${this.showChat ? 'animateSlideInRight' : 'animateSlideOutRight'}"
                     style="z-index: 7">
                    <div class="flex items-center p-m border-b">
                        <vaadin-message-input class="flex-1" @submit="${this._handleSubmit}"></vaadin-message-input>
                        <vaadin-icon class="text-xl mb-xs cursor-pointer" icon="lumo:cross" @click="${() => {
                            this.showOrHideChat(false);
                        }}"></vaadin-icon>
                    </div>
                    <div class="overflow-auto" style="height: calc(100vh - 90px);" id="message-container">
                        <vaadin-message-list .items="${this.items}"></vaadin-message-list>
                    </div>
                </div>

            ` : ''}


            <div class="chat-icon">
                <div class="p-s cursor-pointer relative"
                     @click="${() => this.showOrHideChat(true)}">
                    <img src="/icons/chat-icon.png" alt="Chat Icon" style="width: 50px">
                </div>
            </div>
        `;
    }

    async _handleSubmit(e: MessageInputSubmitEvent) {
        let reply: MessageListItem[] = [];
        if (e.detail.value.toLowerCase() == "hello") {
            reply.push(this.createBotReply("Hello, please write your query I can try searching our FAQ's for you 🙏🏼"));
        } else {
            let results = await FAQEndpoint.findAllByQuestionContainsOrAnswerContains(e.detail.value);
            if (results.length > 0) {
                reply.push(this.createBotReply("I found these results 🤗"));
                results.map(result => {
                    reply.push(this.createBotReply(result.answer));
                })
            }
        }

        let customerName = 'User';
        let customerAbbr = 'AN';
        if (isLoggedIn()) {
            customerName = appStore.currentCustomer.fullName!;
            customerAbbr = appStore.currentCustomer.firstName.charAt(0) + appStore.currentCustomer.lastName.charAt(0);
        }

        if (reply.length <= 0) {
            reply.push(this.createBotReply("Sorry 😔, I did not found anything for that query, please try different query."));
        }

        this.items = [
            ...this.items,
            {
                text: e.detail.value,
                userName: customerName,
                userAbbr: customerAbbr,
                userColorIndex: 3,
            },
            ...reply
        ];
    }

    protected update(changedProperties: PropertyValues) {
        super.update(changedProperties);
        afterNextRender(this, () => this.scrollMessagesToBot());
    }

    scrollMessagesToBot() {
        if (!this.messageContainer) {
            return;
        }

        this.messageContainer.scrollTo({
            top: this.messageContainer.scrollHeight,
            behavior: 'smooth',
        });
    }


    connectedCallback(): void {
        super.connectedCallback();
    }

    private showOrHideChat(show: boolean) {
        if (this.firstLoad) {
            this.items = [
                ...this.items,
                this.createBotReply("Hello welcome to Holdall, How may I help you today?")
            ];
        }
        this.firstLoad = false;
        this.showChat = show;
    }

    private createBotReply(reply: string): MessageListItem {
        return {
            text: reply,
            userName: this.botName,
            userAbbr: this.botAbbr,
            userColorIndex: this.botColorIndex,
        };
    }
}