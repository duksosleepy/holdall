import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement} from 'lit/decorators.js';
import "../components/bread-crumb-component";
import {translate} from "lit-translate";

@customElement('about-us')
export class AboutUs extends AnimationBase {
  render() {
    return html`
        <div class="px-xl" id="featured-categories-container-other">
            <img class="object-fit-cover w-full rounded-l main-banner" src="/images/page-headers/about-hero-bg.jpg"
                 alt="About Us">
            <div class="pt-xl mt-xl flex justify-between items-start flex-col-xs">
                <div class="flex-1 flex px-xl gap-m mt-xl">
                    <h1 class="font-size-landing">${translate("menus.about-us")}</h1>
                    <span class="text-secondary pt-m text-s">The meticulousness in the design room brings<br/> quality luggage for your trip.</span>
                </div>
                <div class="flex-1 mt-xl">
                    <p>
                        Holdall tự hào là nền tảng thương mại điện tử với mạng lưới rộng lớn phân phối và bán lẻ các sản
                        phẩm đa ngành hàng như: Nội thất, hành lý, balo, phụ kiện cắm trại và dã ngoại, thời trang, mỹ
                        phẩm, sản phẩm chăm sóc sức khỏe, làm đẹp, thiết bị gia dụng và đồ dùng thể thao.
                        Ra mắt vào đầu năm 2022, Holdall được xây dựng nhằm mang đến cho người dùng những trải nghiệm
                        tiện nghi, an toàn và nhanh chóng khi mua sắm trực tuyến thông qua phương thức thanh toán và vận
                        hành theo quy trình rõ ràng.
                    </p>
                </div>
            </div>
            <div class="pt-xl mt-xl flex justify-between items-start">
                <div class="flex-1 flex px-xl gap-m mt-xl">
                    <img class="object-fit-cover w-full rounded-l main-banner"
                         src="/images/about-up-images/about-us-1.png" alt="About Us">
                </div>
                <div class="flex-1 mt-xl">
                    <img class="object-fit-cover w-full rounded-l main-banner"
                         src="/images/about-up-images/about-us-2.png" alt="About Us">
                </div>
            </div>
            <div class="pt-xl mt-xl flex justify-between items-start flex-col-xs">
                <div class="flex-1 flex px-xl gap-m mt-xl">
                    <h1 class="font-size-landing">${translate('abt.mission')}</h1>
                    <span class="text-secondary pt-m text-s">Dress to undress the goddess in yourself.</span>
                </div>
                <div class="flex-1 mt-xl">
                    <p>
                        We believe every woman is a goddess, a symbol of beauty and power gathered together in one
                        glance, one smile, one touch. Through our attire, our mission is to show your feminine power and
                        reveal your inner goddess to the world, to make you discover power you never thought you had in
                        yourself.
                    </p>
                </div>
            </div>
        </div>
        <div class="py-xl my-xl flex items-start">
            <div class="flex-1 flex px-xl gap-m mt-xl">
                <img class="w-full" src="/images/about-up-images/about-us-catching.png" alt="About Us">
            </div>
        </div>
        <div class="p-xl mt-xl flex flex-col gap-xl items-center bg-blue-light">
            <h1 class="text-primary-contrast">${translate('abt.our-services')}</h1>
            <div class="flex grid-xs grid-cols-2-xs w-full">
                <div class="flex-1 flex flex-col justify-center gap-s">
                    <div class="flex items-center justify-center">
                        <div class="bg-base rounded-50 p-m flex items-center justify-center">
                            <svg xmlns="http://www.w3.org/2000/svg" width="57" height="56" viewBox="0 0 57 56"
                                 fill="none">
                                <path
                                        d="M52.5584 3.68516C46.2031 2.82854 40.9042 5.00272 36.2622 9.64479L17.5674 28.3395C16.8781 29.0289 16.8781 30.1507 17.5674 30.84L25.4035 38.6761C26.0929 39.3655 27.2146 39.3655 27.904 38.6761L46.5987 19.9813C51.2694 15.3107 53.4109 10.0119 52.5584 3.68516Z"
                                        stroke="#010626" stroke-width="1.5" stroke-miterlimit="10"
                                        stroke-linecap="round"
                                        stroke-linejoin="round"/>
                                <path
                                        d="M24.2655 37.5091L21.8384 41.3598C21.5651 41.7963 20.9573 41.8656 20.5901 41.4985L14.7162 35.6245C14.3531 35.2615 14.4184 34.6537 14.8549 34.3763L18.7056 31.9492"
                                        stroke="#010626" stroke-width="1.5" stroke-miterlimit="10"
                                        stroke-linecap="round"
                                        stroke-linejoin="round"/>
                                <path d="M35.4831 31.0967V41.3965L29.6866 47.193V41.3231" stroke="#010626"
                                      stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M25.1466 20.7607H14.8468L9.05029 26.5572H14.9202" stroke="#010626"
                                      stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path
                                        d="M49.9517 15.8372C47.8224 15.0703 45.8195 13.8343 44.1144 12.1293C42.4094 10.4242 41.1693 8.42131 40.4065 6.29199"
                                        stroke="#010626" stroke-width="1.5" stroke-miterlimit="10"
                                        stroke-linecap="round"
                                        stroke-linejoin="round"/>
                                <path
                                        d="M9.73551 39.8955C2.27068 47.4011 3.8901 52.6796 3.8901 52.6796C3.8901 52.6796 9.17259 54.299 16.6741 46.8341"
                                        stroke="#010626" stroke-width="1.5" stroke-miterlimit="10"
                                        stroke-linecap="round"
                                        stroke-linejoin="round"/>
                                <path d="M14.9079 41.6982L11.2285 45.3776" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                            </svg>
                        </div>
                    </div>
                    <div class="flex flex-col justify-center items-center">
                        <span class="text-l text-primary-contrast">${translate('abt.nation-del')}</span>
                        <span class="text-xs text-primary-contrast">${translate('abt.nation-del-sub')}</span>
                    </div>
                </div>
                <div class="flex-1 flex flex-col justify-center gap-s">
                    <div class="flex items-center justify-center">
                        <div class="bg-base rounded-50 p-m flex items-center justify-center">
                            <svg xmlns="http://www.w3.org/2000/svg" width="57" height="56" viewBox="0 0 57 56"
                                 fill="none">
                                <path d="M39.7422 26.9998L29.5144 23.4061V17.1162" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                                <path d="M29.5144 10.2529L39.7422 13.8427" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                                <path d="M39.7422 17.3947V26.9998L49.97 23.4061V17.1162" stroke="#010626"
                                      stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M49.97 10.2529L39.7422 13.8427" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                                <path d="M39.7422 7L49.97 10.2533L53.2504 13.5297L43.2353 17.2549L39.7422 13.8431"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M39.7418 13.8431L36.2526 17.2549L26.2336 13.5297L29.514 10.2533L39.7418 7"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M14.7178 49.5359V37.8342L25.1854 33.5752V45.2769L14.7178 49.5359Z"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M14.7177 37.8342L4.25 33.5752V45.2769L14.7177 49.5359" stroke="#010626"
                                      stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M4.25 33.5748L14.7177 29.5518L25.1853 33.5748" stroke="#010626"
                                      stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M26.8682 48.2903C26.8682 48.2903 44.2524 51.6171 45.6953 31.7881"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M43.146 31.2618L46.1014 28.9795L48.3876 31.9349" stroke="#010626"
                                      stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M25.7695 8.41214C25.7695 8.41214 8.38527 5.08539 6.94238 24.9144"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M9.4877 25.4406L6.53618 27.7229L4.25 24.7637" stroke="#010626"
                                      stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                            </svg>
                        </div>
                    </div>
                    <div class="flex flex-col justify-center items-center">
                        <span class="text-l text-primary-contrast">${translate('abt.7-days')}</span>
                        <span class="text-xs text-primary-contrast">${translate('abt.7-days-sub')}</span>
                    </div>
                </div>
                <div class="flex-1 flex flex-col justify-center gap-s">
                    <div class="flex items-center justify-center">
                        <div class="bg-base rounded-50 p-m flex items-center justify-center">
                            <svg xmlns="http://www.w3.org/2000/svg" width="57" height="56" viewBox="0 0 57 56"
                                 fill="none">
                                <path d="M13.939 17.4412C13.939 9.73973 20.1825 3.5 27.8801 3.5C35.5816 3.5 41.8213 9.74351 41.8213 17.4412"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M39.7213 25.5057H41.6362C43.3624 25.5057 44.7599 24.1082 44.7599 22.382V20.4859C44.7599 18.7598 43.3624 17.3623 41.6362 17.3623H39.7213V25.5057ZM39.7213 25.5057V26.9674C39.7213 31.0164 36.439 34.2987 32.39 34.2987H30.9282"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M16.0352 25.5057H14.1202C12.3941 25.5057 10.9966 24.1082 10.9966 22.382V20.4859C10.9966 18.7598 12.3941 17.3623 14.1202 17.3623H16.0352V25.5057Z"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M31.3057 34.2946H29.1414C28.5938 34.2946 28.1519 33.8489 28.1519 33.305V32.7044C28.1519 32.1568 28.5976 31.7148 29.1414 31.7148H31.3057C31.8534 31.7148 32.2953 32.1605 32.2953 32.7044V33.305C32.2991 33.8527 31.8534 34.2946 31.3057 34.2946Z"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M35.8875 52.5003H47.3811L45.8627 42.5137C45.5265 40.8367 44.6163 39.3107 43.2943 38.2154C42.4482 37.5204 41.5946 37.0747 40.775 36.8934L36.7335 35.832"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M18.7017 52.2504H8.41675L9.93513 42.5131C10.2675 40.8398 11.1778 39.3139 12.5073 38.2147C13.3496 37.5198 14.207 37.0703 15.0455 36.8852L21.5194 35.0042C21.6592 34.9627 21.7951 34.9022 21.916 34.8192C22.2597 34.5887 22.4826 34.2186 22.5317 33.8107L22.8301 31.2423C22.0218 30.6153 21.3155 29.8485 20.7149 28.976C20.2541 28.3075 19.8877 27.5747 19.5742 26.8269L19.0228 25.5049"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M29.149 15.7527C29.149 15.7527 27.5853 21.1765 18.5015 20.1681C18.2446 19.0425 18.2144 17.8754 18.4561 16.746C18.849 14.9104 19.661 13.1805 20.8886 11.7414C22.7545 9.55447 25.3191 8.20605 28.1481 8.20605C31.37 8.20605 34.2481 9.95484 36.1404 12.6932C36.4917 13.1993 36.7863 13.747 37.0545 14.3023L37.7985 15.8433"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M27.8799 52.5V42.6494" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                                <path d="M27.8799 42.6491L31.657 38.8721" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                                <path d="M27.8799 42.6491L24.1028 38.8721" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                                <path d="M28.6958 13.7852C28.6958 13.7852 29.3681 19.9456 37.1791 19.734"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                            </svg>
                        </div>
                    </div>
                    <div class="flex flex-col justify-center items-center">
                        <span class="text-l text-primary-contrast">${translate('abt.support')}</span>
                        <span class="text-xs text-primary-contrast">Hotline: 0987654321</span>
                    </div>
                </div>
                <div class="flex-1 flex flex-col justify-center gap-s">
                    <div class="flex items-center justify-center">
                        <div class="bg-base rounded-50 p-m flex items-center justify-center">
                            <svg xmlns="http://www.w3.org/2000/svg" width="57" height="56" viewBox="0 0 57 56"
                                 fill="none">
                                <path d="M11.2905 29.5129L17.2209 18.7119" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                                <path d="M18.355 29.5134C17.2952 29.5134 16.4341 28.6523 16.4341 27.5924V26.2637C16.4341 25.2039 17.2952 24.3428 18.355 24.3428C19.4149 24.3428 20.276 25.2039 20.276 26.2637V27.5924C20.276 28.6523 19.4188 29.5134 18.355 29.5134Z"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M10.2894 23.8825C9.22953 23.8825 8.36841 23.0214 8.36841 21.9616V20.6329C8.36841 19.573 9.22953 18.7119 10.2894 18.7119C11.3492 18.7119 12.2103 19.573 12.2103 20.6329V21.9616C12.2103 23.0214 11.3492 23.8825 10.2894 23.8825Z"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M37.9231 33.8423L25.4661 27.8027" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                                <path d="M41.426 35.541L46.433 37.9685L51.6659 40.5051C53.0609 41.1831 53.6453 42.8625 52.9673 44.2574C52.2894 45.6523 50.61 46.2368 49.2151 45.5588L46.5109 44.2457C45.116 43.5677 44.5315 41.8884 45.2095 40.4934L46.433 37.9685"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M37.8607 35.3848L25.4661 41.397" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                                <path d="M41.3521 33.6938L46.4642 31.2156L46.8149 31.0442L51.6621 28.6946C53.057 28.0167 53.6415 26.3373 52.9635 24.9423C52.2855 23.5474 50.6061 22.9629 49.2112 23.6409L46.5071 24.954C45.1121 25.632 44.5277 27.3114 45.2057 28.7063L46.6279 31.1377"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M37.7283 34.6875C37.7283 33.6121 38.6011 32.7393 39.6765 32.7393C40.7519 32.7393 41.6247 33.6121 41.6247 34.6875C41.6247 35.7629 40.7519 36.6357 39.6765 36.6357C38.6011 36.6357 37.7283 35.7629 37.7283 34.6875Z"
                                      stroke="#010626" stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M25.9962 34.6871H4.25V13.5371H36.5712V28.7996" stroke="#010626"
                                      stroke-width="1.5" stroke-miterlimit="10" stroke-linecap="round"
                                      stroke-linejoin="round"/>
                                <path d="M27.9561 34.6875H34.0501" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"
                                      stroke-dasharray="0.01 0.01"/>
                                <path d="M9.41284 13.5373V9.33301H41.6249V24.3422" stroke="#010626" stroke-width="1.5"
                                      stroke-miterlimit="10" stroke-linecap="round" stroke-linejoin="round"/>
                            </svg>
                        </div>
                    </div>
                    <div class="flex flex-col justify-center items-center">
                        <span class="text-l text-primary-contrast">${translate('abt.mem-offer')}</span>
                        <span class="text-xs text-primary-contrast">${translate('abt.mem-sub')}</span>
                    </div>
                </div>
            </div>
        </div>
        <div class="px-xl bg-grey p-0-xs py-s-xs">
          <div class="p-xl p-0-xs flex flex-col justify-center items-start">
            <div class="flex-1 flex gap-m m-xl p-xl mb-0 pb-0 flex-col-xs gap-0-xs pb-l">
              <h1 class="font-size-landing m-0-xs">${translate("membership.why-us")}</h1>
              <span class="text-secondary pt-m text-s p-0-xs">${translate("membership.why-us-sub")}</span>
            </div>
            <div class="flex-1 flex gap-m m-xl p-xl mt-0 pt-0 justify-between grid-xs grid-cols-2-xs">
              <img class="w-240" src="/images/account/why-us-1.png" alt="why-choose-1">
              <img class="w-240" src="/images/account/why-us-2.png" alt="why-choose-1">
              <img class="w-240" src="/images/account/why-us-3.png" alt="why-choose-1">
              <img class="w-240" src="/images/account/why-us-4.png" alt="why-choose-1">
            </div>
          </div>
        </div>
    `;
  }

  connectedCallback() {
    super.connectedCallback();
    this.scrollToTop();
  }
}