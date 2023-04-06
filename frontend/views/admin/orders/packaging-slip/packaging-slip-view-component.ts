import SalesOrder from 'Frontend/generated/com/xor/holdall/data/model/salesorder/SalesOrder';
import {AnimationBase} from 'Frontend/view';
import {html} from 'lit';
import {customElement, query, state} from 'lit/decorators.js';
import '@vaadin/button';
import jsPDF from 'jspdf';
import html2canvas from 'html2canvas';

@customElement('packing-slip-view-component')
export class PackagingSlipViewComponent extends AnimationBase {
  @state()
  salesOrder: SalesOrder | undefined = undefined;

  @query('#print-page')
  printContent: any;

  render() {
    if (!this.salesOrder) {
      return html``;
    }

    return html`<div class="flex flex-col gap-m p-m" id="print-page">
        <div class="flex gap-s">
          <!-- <img width="100px" src="/images/VMLogo.png" alt="" /> -->
          <h5 class="text-center flex-1">Packaging Slip</h5>
          <h5 class="text-right pr-m">Brandbucket</h5>
        </div>
        <p>Here is some content for testing!!</p>
      </div>
      <div class="flex flex-row">
        <vaadin-button theme="primary" @click="${() => this.printDoc()}">Print</vaadin-button>
      </div>`;
  }

  async printDoc() {
    if (this.printContent) {
      console.log(this.printContent);
      var orderNo: string = this.salesOrder?.orderNo!;
      html2canvas(this.printContent).then((elemnt) => {
        var imgData = elemnt.toDataURL('image/png');
        var doc = new jsPDF('p', 'mm');
        var doc = new jsPDF({ unit: 'mm', format: [210, 297] });
        console.log('printing maybe');
        doc.addImage(imgData, 'PNG', 1, 1, 100, 100);
        doc.save('packing_slip_' + orderNo + '.pdf');
      });
    }
  }
}
