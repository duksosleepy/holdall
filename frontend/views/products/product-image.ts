import ProductGroup from 'Frontend/generated/com/xor/holdall/data/model/product/ProductGroup';
import {css, html, LitElement} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import ProductVariation from "Frontend/generated/com/xor/holdall/data/model/product/ProductVariation";
import Product from "Frontend/generated/com/xor/holdall/data/model/product/Product";

@customElement('product-image')
export class ProductImage extends LitElement {
  @state()
  product: ProductGroup = {} as ProductGroup;

  @state()
  productVariation: ProductVariation = {} as ProductVariation;

  @query('#product-img')
  productImage: any;

  render() {
    if (!this.product || !this.product.id) {
      return html``;
    }

    let currentProduct : Product = this.product;
    if (this.productVariation && this.productVariation.featuredImage) {
      currentProduct = this.productVariation;
    }

    return html`
      <div class="main-container">
        <div
          id="main-container"
          @mouseover=${(evt: MouseEvent) => this.mouseMove(evt)}
          @mouseout=${(evt: CustomEvent) => this.mouseOut(evt)}
          @mousemove=${(evt: MouseEvent) => this.mouseMove(evt)}
        >
          ${currentProduct.featuredImage && currentProduct.featuredImage.mediaPath!.length > 0
            ? html`<img
                id="product-img"
                src="${'/app_uploads/media/' + currentProduct.featuredImage.mediaPath!.replace(/^.*[\\\/]/, '')}"
                alt="${this.product.name}"
              />`
            : html`<img src="/images/no-image.png" alt="${this.product.name}" />`}
        </div>
        ${currentProduct.imgGallery.length > 0
          ? html`<div class="image-gallery">
              <img
                src="${'app_uploads/media/' + currentProduct.featuredImage?.mediaPath!.replace(/^.*[\\\/]/, '')}"
                alt=""
                @click=${(evt: CustomEvent) => this.changeFeaturedImg(currentProduct.featuredImage?.mediaPath!)}
                class="selected"
              />
              ${currentProduct.imgGallery.map((img) => {
                return html`<img
                  src="${'app_uploads/media/' + img?.mediaPath!.replace(/^.*[\\\/]/, '')}"
                  alt=""
                  @click=${(evt: CustomEvent) => this.changeFeaturedImg(img?.mediaPath!)}
                />`;
              })}
            </div>`
          : html``}
      </div>
    `;
  }

  changeFeaturedImg(imgPath: string) {
    if (!this.productImage) {
      return;
    }
    (this.productImage as HTMLImageElement).src = '/app_uploads/media/' + imgPath.replace(/^.*[\\\/]/, '');
  }

  mouseMove(evt: MouseEvent) {
    if (!evt || !evt.target) {
      return;
    }

    var target = evt.target as HTMLElement;
    var x = evt.clientX - target.offsetLeft;
    var y = evt.clientY - target.offsetTop;
    if (this.productImage) {
      var img = this.productImage as HTMLImageElement;
      img.style.transformOrigin = `${x}px ${y}px`;
      img.style.transform = 'scale(1.6)';
    }
  }

  mouseOut(evt: CustomEvent<any>) {
    if (this.productImage) {
      var img = this.productImage as HTMLImageElement;
      img.style.transformOrigin = `center center`;
      img.style.transform = 'scale(1)';
    }
  }

  mouseOver(evt: CustomEvent<any>) {}

  static styles = css`
    .main-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
    }

    #main-container {
      overflow: hidden;
    }

    #product-img {
      transform-origin: center center;
      object-fit: cover;
      height: 100%;
      width: 75%;
      cursor: zoom-in;
    }

    .image-gallery {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: 10px;
      margin-top: 1rem;
    }

    .image-gallery img {
      width: 100px;
      cursor: pointer;
      border: 8px solid #eee;
    }

    @media (min-width: 501px) and (max-width: 850px) {
      .main-container {
        margin-bottom: 4rem;
      }
      .img_producto_container {
        width: 300px;
      }

      .image-gallery {
        grid-template-columns: repeat(6, 1fr);
      }

      .image-gallery img {
        width: 90px;
      }
    }

    @media (max-width: 500px) {
      .main-container {
        margin-bottom: 1rem;
      }

      .img_producto_container {
        width: 100%;
      }

      .img_producto_container img {
        width: 100%;
      }

      .image-gallery {
        grid-template-columns: repeat(3, 1fr);
      }

      .image-gallery img {
        width: 90px;
      }

      #product-img {
        width: 100%;
      }
    }
  `;
}
