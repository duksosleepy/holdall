package com.xor.holdall.endpoint.customer;

import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.xor.groundwork.result.OperationResult;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.user.customer.cart.CustomerWishList;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.holdall.data.repository.customer.CustomerWishListRepository;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.utils.EComAppUtils;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.annotation.security.PermitAll;
import java.util.Objects;

@Endpoint
@AnonymousAllowed
public class CustomerWishListEndpoint {
    private final CustomerRepository customerRepository;

    private final CustomerWishListRepository wishListRepository;

    private final ProductGroupRepository groupRepository;

    public CustomerWishListEndpoint(CustomerRepository customerRepository, CustomerWishListRepository wishListRepository, ProductGroupRepository groupRepository) {
        this.customerRepository = customerRepository;
        this.wishListRepository = wishListRepository;
        this.groupRepository = groupRepository;
    }

    @Nullable
    public CustomerWishList getCurrentUserWishList() {
        var customer = EComAppUtils.getCurrentCustomer(customerRepository);
        if (Objects.isNull(customer)) {
            return null;
        }

        CustomerWishList foundWishList = wishListRepository.findByCustomerId(customer.getId());
        if (Objects.isNull(foundWishList)) {
            foundWishList = new CustomerWishList();
            foundWishList.setCustomer(customer);
            return wishListRepository.save(foundWishList);
        }

        return foundWishList;
    }

    @Nonnull
    public OperationResult<Boolean> addItemToWishList(ProductGroup product) {
        var wishList = getCurrentUserWishList();
        if (Objects.isNull(wishList)) {
            return OperationResult.error("Sorry, Unable to find your list!");
        }

        if (wishList.getItems().contains(product)) {
            return OperationResult.error(SecurityUtils.isUserLoggedIn() ? "Sorry, Unable to find your list!" : "Please login to use wishlist!");
        }

        wishList.getItems().add(product);
        var save = wishListRepository.save(wishList);
        return OperationResult.ok(Boolean.TRUE);
    }

    @Nonnull
    public OperationResult<Boolean> addItemToWishListFromId(long id) {
        var product = groupRepository.findById(id).orElse(null);
        if (product == null) {
            return OperationResult.error("Unable to find product!");
        }

        var wishList = getCurrentUserWishList();
        if (Objects.isNull(wishList)) {
            return OperationResult.error(SecurityUtils.isUserLoggedIn() ? "Sorry, Unable to find your list!" : "Please login to use wishlist!");
        }

        if (wishList.getItems().contains(product)) {
            return OperationResult.error("Product is already in your wishlist!");
        }

        wishList.getItems().add(product);
        var save = wishListRepository.save(wishList);
        return OperationResult.ok(Boolean.TRUE);
    }

    @Nonnull
    public OperationResult<Boolean> removeItemFromWishList(ProductGroup product) {
        var wishList = getCurrentUserWishList();
        if (Objects.isNull(wishList)) {
            return OperationResult.error(SecurityUtils.isUserLoggedIn() ? "Sorry, Unable to find your list!" : "Please login to use wishlist!");
        }

        wishList.getItems().remove(product);
        var save = wishListRepository.save(wishList);
        return OperationResult.ok(Boolean.TRUE);
    }

    @Nonnull
    public Integer getWishListItemCount() {
        var wishList = getCurrentUserWishList();
        if (Objects.isNull(wishList)) {
            return -1;
        }

        return wishList.getItems().size();
    }


}
