import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';

@customElement('about-us')
export class AboutUs extends AnimationBase {
  render() {
    return html`<div class="w-full bg-contrast-90 text-primary-contrast">
        <div class="container">
          <div class="w-full p-l">
            <h1 class="m-0 text-primary-contrast">About Us</h1>
          </div>
        </div>
      </div>
      <div class="container">
        <div class="flex flex-col pt-xl pb-xl">
          <div>
            <h2>Our Inception</h2>
            <p>
              Over the last decade, India has emerged as a leading nation to provide quality goods at affordable prices
              to the nations of the World. More and more countries have now began turning to India for sourcing great
              products at affordable prices. Also with growing Indian economy, the importance and use of merchandise in
              India is growing faster than ever to Promote/Sell/Retain their customers. However, there was no website or
              service that provided a host of products under one umbrella with capability & integrity to deliver quality
              goods to your doorstep. As a result customers struggled to find a manufacturer or a dealer who could
              provide them quality goods within their budgeted range. This led to the birth of VardiMakers in 2017.
            </p>
          </div>
          <div>
            <h2>Who We Are?</h2>
            <p>
              Vardi - Meaning Uniform. And we strive hard in bringing uniformity in your company branding. VardiMakers
              is a young organization with a dynamic and energetic team that is hungry for success. At our core, we are
              a manufacturing company with product delivery as our heart and
            </p>
            <p>
              service delivery as our soul. VardiMakers, as the name suggests, is a Uniform & Merchandise Manufacturing
              and Supply firm with a focus on fulfilling organizational requirements. But we're not just another
              traditional manufacturer, With the help of our technology solution we
            </p>
            <p>
              ensure you get a wide range of option delivered to you right in time at cheap prices. Right from the most
              painful part of your Uniform needs which never comes right to weather you want mugs, key chains, caps,
              USB's,
            </p>
            <p>
              T-shirts or any other product, VardiMakers can get you all of these items and more with our expert and
              skilled team. We assist you in developing Tailor made Uniforms and Company branded Merchandise customized
              to your needs to help your company stand out from the crowd !
            </p>
          </div>
          <div>
            <h2>How Do We Work?</h2>
            <p>
              We have a good lean manufacturing units consisting of 75 employees with a good mix of varied skills
              including full time graphics designers who will help you design products as per your requirements. We have
              an In-House Stitching unit in Pune, Mumbai & Tirupur with a capability to deliver All types of Uniforms,
              Tshirt, Industrial Suits, Caps, Blazers, Mugs, Umbrellas, Bags etc. Apart from this we also work with 40+
              other manufacturing units with who we work collaboratively for large and wide range of product
              requirements. We also have strategic tie ups with Leading Courier Service Providers / Air / Road & Rail
              Transport systems to ensure timely delivery of goods
            </p>
          </div>
        </div>
      </div>`;
  }
}
