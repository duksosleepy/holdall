package com.xor.holdall.data.repository.footer;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.footer.FooterDetails;
import org.springframework.stereotype.Repository;

@Repository
public interface FooterDetailsRepository extends GWPagingSortingAndSearchRepo<FooterDetails, Long> {
}
