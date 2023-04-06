package com.xor.holdall.config;

import com.xor.groundwork.config.AppTimeZoneConfig;
import com.xor.groundwork.domain.model.organization.Organization;
import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.domain.model.user.role.AppUserRole;
import com.xor.groundwork.domain.repositories.AppUserDataRepository;
import com.xor.groundwork.domain.repositories.OrganizationRepo;
import com.xor.holdall.data.model.user.roles.SystemAdministrator;
import com.xor.holdall.data.service.product.ProductGroupService;
import com.xor.holdall.data.service.product.ProductService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Service
public class AppDataInitializer {

	@Autowired
	AppUserDataRepository userRepo;

	@Autowired
	ProductGroupService groupService;

	@Autowired
	ProductService productService;

	@Autowired
	OrganizationRepo organizationRepo;

	private boolean updateCategories = false;

	@PostConstruct
	public void postConstruct() {
		if (userRepo.count() <= 0) {
			createDefaultAdminUser();
		}

		if (updateCategories) {
			groupService.findAll().forEach(group -> {
				if (CollectionUtils.isNotEmpty(group.getVariations())) {
					group.getVariations().forEach(variation -> {
						variation.setProductCategory(group.getProductCategory());
						productService.save(variation);
					});
				}
			});
		}
	}

	private void createDefaultAdminUser() {
		AppUser admin = new AppUser();
		admin.setCreationDate(LocalDateTime.now(AppTimeZoneConfig.DEFAULT_TIME_ZONE_ID));
		admin.setFirstName("System");
		admin.setLastName("Admin");
		admin.setUsername("admin@holdall.com");
		admin.setPassword("$2a$10$caFgHPIFGmOv8MY42dwy8ughQhiRorhLxutjb58hEIMAxH1p7tY2W");
		admin.setRepeatPassword("$2a$10$caFgHPIFGmOv8MY42dwy8ughQhiRorhLxutjb58hEIMAxH1p7tY2W");
		admin.setMobileNo("7768005773");

		Set<AppUserRole<?>> roles = new HashSet<>();
		SystemAdministrator adminRole = new SystemAdministrator();
		adminRole.setUser(admin);
		roles.add(adminRole);

		Organization org = new Organization();
		org.setOrganizationName("Holdall");
		org.setOrderPrefix("HA-");
		Organization saved = organizationRepo.save(org);

		admin.setRole(roles);
		admin.setOrganization(saved);

		Set<Organization> userOrganizations = new HashSet<>();
		userOrganizations.add(saved);
		admin.setUserOrganizations(userOrganizations);

		userRepo.save(admin);
	}
}
