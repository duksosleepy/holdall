package com.xor.holdall.data.excel;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xor.groundwork.commons.utils.HasLogger;
import com.xor.holdall.data.excel.postal.AllPostalDataFromJSON;
import com.xor.holdall.data.excel.postal.JSONCommune;
import com.xor.holdall.data.excel.postal.JSONDistrict;
import com.xor.holdall.data.excel.postal.JSONProvince;
import com.xor.holdall.data.model.postal.PostalCountry;
import com.xor.holdall.data.model.postal.PostalDistrict;
import com.xor.holdall.data.model.postal.PostalProvince;
import com.xor.holdall.data.model.postal.PostalWard;
import com.xor.holdall.data.repository.postal.PostalDistrictRepository;
import com.xor.holdall.data.repository.postal.PostalProvinceRepository;
import com.xor.holdall.data.repository.postal.PostalWardRepository;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.util.List;
import java.util.Objects;

@Service
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class ExcelDataImporter implements HasLogger {

    private final PostalDistrictRepository postalDistrictRepository;

    private final PostalProvinceRepository provinceRepository;

    private final PostalWardRepository postalWardRepository;

    public ExcelDataImporter(PostalDistrictRepository postalDistrictRepository, PostalProvinceRepository provinceRepository,
                             PostalWardRepository postalWardRepository) {
        this.postalDistrictRepository = postalDistrictRepository;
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
        ObjectMapper objectMapper = new ObjectMapper();

        try (InputStream file = getClass().getResourceAsStream("/postal_data_vietnam.json")) {
            AllPostalDataFromJSON allPostalDataFromJson = objectMapper.readValue(file, AllPostalDataFromJSON.class);
            List<JSONProvince> allProvince = allPostalDataFromJson.getProvince();
            for (JSONProvince jsonProvince : allProvince) {
                var province = provinceRepository.findByCode(jsonProvince.getIDProvince());
                if (Objects.isNull(province)) {
                    province = provinceRepository.findByName(jsonProvince.getName());
                }

                if (Objects.isNull(province)) {
                    province = new PostalProvince(jsonProvince.getName(), jsonProvince.getIDProvince(), PostalCountry.VIETNAM);
                    provinceRepository.save(province);
                    logInfo("Saved Province: " + province.getName());
                }
            }

            List<JSONDistrict> allDistricts = allPostalDataFromJson.getDistrict();
            for (JSONDistrict jsonDistrict : allDistricts) {
                PostalProvince postalProvince = provinceRepository.findByCode(jsonDistrict.getIDProvince());
                if (Objects.isNull(postalProvince)) {
                    logWarning(jsonDistrict.getIDProvince() + " Not found ignoring district : " + jsonDistrict.getName());
                    continue;
                }

                var postalDistrict = postalDistrictRepository.findByNameAndProvinceId(jsonDistrict.getName(),
                        postalProvince.getId());
                if (Objects.isNull(postalDistrict)) {
                    postalDistrict = new PostalDistrict();
                    postalDistrict.setName(jsonDistrict.getName());
                    postalDistrict.setCode(jsonDistrict.getIDDistrict());
                    postalDistrict.setVnPostCode(jsonDistrict.getIDDistrict());
                    postalDistrict.setProvince(postalProvince);
                    postalDistrictRepository.save(postalDistrict);
                    logInfo("Saved District: " + postalDistrict.getName());
                }
            }

            List<JSONCommune> allCommunes = allPostalDataFromJson.getCommune();
            for (JSONCommune jsonCommune : allCommunes) {
                var postalDistrict = postalDistrictRepository.findByCode(jsonCommune.getIDDistrict());
                if (Objects.isNull(postalDistrict)) {
                    logWarning(jsonCommune.getIDDistrict() + " Not found ignoring commune : " + jsonCommune.getName());
                    continue;
                }
                var postalWard = postalWardRepository.findByWardCodeAndDistrictId(jsonCommune.getIDCommune(), postalDistrict.getId());
                if (Objects.nonNull(postalWard)) {
                    continue;
                }

                postalWard = postalWardRepository.findByWardNameAndDistrictId(jsonCommune.getName(), postalDistrict.getId());
                if (Objects.nonNull(postalWard)) {
                    continue;
                }

                postalWard = new PostalWard(jsonCommune.getName(), jsonCommune.getIDCommune(), postalDistrict);
                postalWardRepository.save(postalWard);
                logInfo("Saved Ward: " + postalWard.getWardName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
