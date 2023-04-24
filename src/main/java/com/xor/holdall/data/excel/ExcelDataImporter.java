package com.xor.holdall.data.excel;

import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.model.postal.*;
import com.xor.holdall.data.repository.postal.PostalDistrictRepository;
import com.xor.holdall.data.repository.postal.PostalLevelRepository;
import com.xor.holdall.data.repository.postal.PostalProvinceRepository;
import com.xor.holdall.data.repository.postal.PostalWardRepository;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Objects;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class ExcelDataImporter implements HasLogger {

    private final PostalDistrictRepository postalDistrictRepository;

    private final PostalLevelRepository postalLevelRepository;

    private final PostalProvinceRepository provinceRepository;

    private final PostalWardRepository postalWardRepository;

    public ExcelDataImporter(PostalDistrictRepository postalDistrictRepository,
                             PostalLevelRepository postalLevelRepository, PostalProvinceRepository provinceRepository,
                             PostalWardRepository postalWardRepository) {
        this.postalDistrictRepository = postalDistrictRepository;
        this.postalLevelRepository = postalLevelRepository;
        this.provinceRepository = provinceRepository;
        this.postalWardRepository = postalWardRepository;
    }

    @PostConstruct
    public void postConstruct() {
        if (postalWardRepository.count() <= 0) {
            this.importData();
        }
    }

    public void importData() {
        logInfo("Reading excel Sheet");

        try (InputStream file = getClass().getResourceAsStream("/postal_data_vietnam.xlsx");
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

                String wardCode = row.getCell(0).getStringCellValue();
                String wardName = row.getCell(1).getStringCellValue();

                if (StringUtils.isBlank(wardCode) || StringUtils.isBlank(wardName)) {
                    logInfo("Ignoring: " + rowNo);
                    continue;
                }


                String provinceCode = row.getCell(4).getStringCellValue();
                String provinceName = row.getCell(5).getStringCellValue();
                var province = provinceRepository.findByCode(provinceCode);
                if (Objects.isNull(province)) {
                    province = provinceRepository.findByName(provinceName);
                }

                if (Objects.isNull(province)) {
                    province = new PostalProvince(provinceName, provinceCode, PostalCountry.VIETNAM);
                    province = provinceRepository.save(province);
                }

                String district = row.getCell(3).getStringCellValue();
                var postalDistrict = postalDistrictRepository.findByNameAndProvinceId(district, province.getId());
                if (Objects.isNull(postalDistrict)) {
                    postalDistrict = new PostalDistrict();
                    postalDistrict.setName(district);
                    postalDistrict.setProvince(province);
                    postalDistrict = postalDistrictRepository.save(postalDistrict);
                }

                String level = row.getCell(2).getStringCellValue();
                var postalLevel = postalLevelRepository.findByLevelAndDistrictId(level, postalDistrict.getId());
                if (Objects.isNull(postalLevel)) {
                    postalLevel = new PostalLevel();
                    postalLevel.setLevel(level);
                    postalLevel.setDistrict(postalDistrict);
                    postalLevel = postalLevelRepository.save(postalLevel);
                }

                var postalWard = postalWardRepository.findByWardCodeAndLevelId(wardCode, postalLevel.getId());
                if (Objects.nonNull(postalWard)) {
                    continue;
                }

                postalWard = postalWardRepository.findByWardNameAndLevelId(wardName, postalLevel.getId());
                if (Objects.nonNull(postalWard)) {
                    continue;
                }

                postalWard = new PostalWard(wardName, wardCode, postalLevel);
                postalWard = postalWardRepository.save(postalWard);

//                logInfo("Processed Row: " + rowNo);
                rowNo++;
            }
            logInfo("Processed " + rowNo + " rows");
            file.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
        }
    }

}
