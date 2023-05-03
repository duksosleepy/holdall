import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import "../components/bread-crumb-component";

@customElement('about-us')
export class AboutUs extends AnimationBase {
  render() {
    return html`
      <bread-crumb-component .crumbText="${'About Us'}"></bread-crumb-component>
      <div class="container">
            <div class="flex flex-col pt-xl pb-xl">
                <div>
                    <p>
                        Holdall tự hào là nền tảng thương mại điện tử với mạng lưới rộng lớn phân phối và bán lẻ các sản
                        phẩm đa ngành hàng như: Nội thất, hành lý, balo, phụ kiện cắm trại và dã ngoại, thời trang, mỹ
                        phẩm, sản phẩm chăm sóc sức khỏe, làm đẹp, thiết bị gia dụng và đồ dùng thể thao. </p>
                    <p>Ra mắt vào đầu năm 2022, Holdall được xây dựng nhằm mang đến cho người dùng những trải nghiệm
                        tiện nghi, an toàn và nhanh chóng khi mua sắm trực tuyến thông qua phương thức thanh toán và vận
                        hành theo quy trình rõ ràng.</p>
                </div>
            </div>
        </div>`;
  }
}
