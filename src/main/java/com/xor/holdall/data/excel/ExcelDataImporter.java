package com.xor.holdall.data.excel;

import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.holdall.data.model.postal.PostalAddress;
import com.xor.holdall.data.model.postal.PostalState;
import com.xor.holdall.data.model.user.customer.Customer;
import com.xor.holdall.data.model.user.customer.CustomerShippingAddress;
import com.xor.holdall.data.service.user.customer.CustomerService;
import com.xor.holdall.endpoint.user.CustomerEndpoint;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Iterator;
import java.util.Objects;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class ExcelDataImporter implements HasLogger {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AppUserDataRepository appUserDataRepository;

    @Autowired
    private CustomerEndpoint customerEndpoint;

    // @PostConstruct
    // public void postConstruct() {
    // this.importData();
    // }

    public void importData() {
        logInfo("Reading excel Sheet");

        try (InputStream file = getClass().getResourceAsStream("/PICT_Customer_Data_final.xlsx");
                XSSFWorkbook workbook = new XSSFWorkbook(file)) {
            XSSFSheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();
            boolean ignoreFirst = true;
            var rowNo = 1;
            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                if (ignoreFirst) {
                    ignoreFirst = false;
                    continue;
                }

                String email = row.getCell(0).getStringCellValue();
                String mobileNo = row.getCell(8).getStringCellValue();

                AppUser findByUsernameOrMobileNo = appUserDataRepository.findByUsernameOrMobileNo(email, mobileNo);
                if (findByUsernameOrMobileNo != null) {
                    logInfo("Row no " + rowNo + " ignored >> dupilicate");
                    continue;
                }

                Customer customer = new Customer();
                customer.setPasswordExpired(true);
                String firstName = row.getCell(1).getStringCellValue();
                String lastName = row.getCell(2).getStringCellValue();
                String billingAddressLine1 = row.getCell(3).getStringCellValue();
                String billingAddressLine2 = row.getCell(4).getStringCellValue();
                String billingCity = row.getCell(5).getStringCellValue();
                String billingPin = row.getCell(6).getStringCellValue();
                String billingState = row.getCell(7).getStringCellValue();

                customer.setUsername(email);
                customer.setPassword("EXPIRED");
                customer.setFirstName(firstName);
                customer.setLastName(lastName);
                customer.setMobileNo(mobileNo);

                PostalAddress fromExcel = new PostalAddress();
                fromExcel.setAddressAttention(firstName + " " + lastName);
                fromExcel.setAddressLine1(billingAddressLine1);
                fromExcel.setAddressLine2(billingAddressLine2);
                fromExcel.setAddressTitle("Other");
                fromExcel.setCity(billingCity);
                fromExcel.setPin(billingPin);

                PostalState postalState = PostalState.forDisplayName(billingState);
                if (postalState == null) {
                    logInfo("Row no " + rowNo + " ignored >> State parsing : " + billingState);
                    continue;
                }
                fromExcel.setState(postalState);

                PostalAddress billingAddress = new PostalAddress(fromExcel);

                String shippingAddressLine1 = row.getCell(9).getStringCellValue();
                String shippingAddressLine2 = row.getCell(10).getStringCellValue();
                String shippingCity = row.getCell(11).getStringCellValue();
                String shippingPin = row.getCell(12).getStringCellValue();
                String shippingState = row.getCell(13).getStringCellValue();

                PostalAddress fromExcelShipping = new PostalAddress();
                fromExcelShipping.setAddressAttention(firstName + " " + lastName);
                fromExcelShipping.setAddressLine1(shippingAddressLine1);
                fromExcelShipping.setAddressLine2(shippingAddressLine2);
                fromExcelShipping.setAddressTitle("Other");
                fromExcelShipping.setCity(shippingCity);
                fromExcelShipping.setPin(shippingPin);

                PostalState postalStateShipping = PostalState.forDisplayName(shippingState);
                if (postalStateShipping == null) {
                    logInfo("Row no " + rowNo + " ignored >> State parsing (Shipping) : " + shippingState);
                    continue;
                }
                fromExcelShipping.setState(postalStateShipping);

                CustomerShippingAddress shippingAddress = new CustomerShippingAddress(fromExcelShipping);

                customer.setBillingAddress(billingAddress);
                customer.getShippingAddresses().add(shippingAddress);

                var result = customerService.save(customer);
                if (Objects.nonNull(result)) {
                    logInfo("Processed Row: " + rowNo);
                    rowNo++;
                } else {
                    logInfo("Failed to save " + customer.getName());
                }
            }
            logInfo("Processed " + rowNo + " rows");
            file.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
        }
    }

}
