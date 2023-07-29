import {AnimationBase} from "Frontend/view";
import {customElement, state} from "lit/decorators.js";
import {html} from "lit";
import ClientTestimonial from "Frontend/generated/com/xor/holdall/data/model/testimonial/ClientTestimonial";

@customElement("testimonial-component")
export class TestimonialComponent extends AnimationBase {

    @state()
    testimonial: ClientTestimonial | undefined = undefined;

    render() {

        if (!this.testimonial) {
            return '';
        }

        return html`
            <div class="flex flex-col items-center justify-center testimonial-data-container"
                 style="position: relative; 
                 width: 100%; 
                 height: 235px">
                <h1 class="pl-s text-center whitespace-normal">${this.testimonial.testimonialText}</h1>
                <span>${this.testimonial.clientName}</span>
            </div>`
    }

}