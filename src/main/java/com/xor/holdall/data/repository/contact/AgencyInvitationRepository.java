package com.xor.holdall.data.repository.contact;

import com.xor.groundwork.springboot.data.repository.GWPagingSortingAndSearchRepo;
import com.xor.holdall.data.model.contact.AgencyInvitation;

public interface AgencyInvitationRepository extends GWPagingSortingAndSearchRepo<AgencyInvitation, Long> {
    public AgencyInvitation findByMailId(String mailId);
}
