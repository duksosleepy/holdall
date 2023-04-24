package com.xor.holdall.endpoint.customer;

import com.xor.groundwork.domain.model.user.AppUser;
import com.xor.groundwork.springboot.data.settings.GWPagingAndSortingRepoSettings;
import com.xor.holdall.data.model.user.customer.cart.CartItem;
import com.xor.holdall.data.model.user.customer.cart.CustomerCart;
import com.xor.holdall.data.repository.customer.CartItemRepository;
import com.xor.holdall.data.repository.customer.CustomerCartRepo;
import com.xor.holdall.data.repository.customer.CustomerRepository;
import com.xor.vaadinstarter.utils.SecurityUtils;
import dev.hilla.Endpoint;
import dev.hilla.Nonnull;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.security.PermitAll;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;

@Endpoint
@PermitAll
public class CustomerCartEndpoint {
    private final CustomerRepository customerRepository;

    private final CustomerCartRepo cartRepo;
    private final CartItemRepository itemRepo;

    @Autowired
    public CustomerCartEndpoint(CustomerRepository customerRepository, CustomerCartRepo cartRepo, CartItemRepository itemRepo) {
        this.customerRepository = customerRepository;
        this.cartRepo = cartRepo;
        this.itemRepo = itemRepo;
    }

    public CustomerCart getCurrentUserCart() {
        AppUser currentAppUser = SecurityUtils.getCurrentAppUser();
        if (Objects.isNull(currentAppUser)) {
            return null;
        }

        var customer = customerRepository.findByUserAccountId(currentAppUser.getId());
        if (Objects.isNull(customer)) {
            return null;
        }
        
        CustomerCart foundCart = cartRepo.findByCustomerId(customer.getId());
        if (Objects.isNull(foundCart)) {
            foundCart = new CustomerCart();
            foundCart.setCustomer(customer);
            CustomerCart save = cartRepo.save(foundCart);
            return save;
        }

        return foundCart;
    }

    @Nonnull
    public CustomerCart updateCart(@Nonnull Set<@Nonnull CartItem> items) {
        CustomerCart currentUserCart = this.getCurrentUserCart();

        if (Objects.isNull(currentUserCart)) {
            return null;
        }

        if (CollectionUtils.isEmpty(items)) {
            return currentUserCart;
        }

        if (CollectionUtils.isNotEmpty(currentUserCart.getItems())) {
            Iterator<CartItem> iterator = items.iterator();
            while (iterator.hasNext()) {
                CartItem item = iterator.next();
                boolean contained = false;

                Iterator<CartItem> userCartItr = currentUserCart.getItems().iterator();
                while (userCartItr.hasNext()) {
                    var cartItem = userCartItr.next();
                    if (cartItem.equals(item)) {
                        cartItem.setQuantity(cartItem.getQuantity() + item.getQuantity());
                        contained = true;
                    }
                }

                if (!contained) {
                    currentUserCart.getItems().add(item);
                }
            }

            CustomerCart save = cartRepo.save(currentUserCart);
            return save;
        }

        currentUserCart.setItems(items);
        CustomerCart save = cartRepo.save(currentUserCart);
        return save;
    }

    @Nonnull
    public boolean updateItemQuantity(@Nonnull CartItem item, Double newQuantity) {
        CustomerCart currentUserCart = this.getCurrentUserCart();
        if (Objects.isNull(currentUserCart)) {
            return false;
        }
        boolean containsInCart = false;
        if (CollectionUtils.isNotEmpty(currentUserCart.getItems())) {
            Set<CartItem> currentUserCartItems = currentUserCart.getItems();
            for (CartItem cartItem : currentUserCartItems) {
                if (cartItem.equals(item)) {
                    cartItem.setQuantity(newQuantity);
                    containsInCart = true;
                    break;
                }
            }
        }

        if (!containsInCart) {
            item.setQuantity(newQuantity);
            currentUserCart.getItems().add(item);
        }
        CustomerCart save = cartRepo.save(currentUserCart);
        return save != null;
    }

    @Nonnull
    public boolean removeItem(@Nonnull CartItem item) {
        CartItem itemToRemove = null;
        CustomerCart currentUserCart = this.getCurrentUserCart();

        if (Objects.isNull(currentUserCart)) {
            return false;
        }

        if (CollectionUtils.isNotEmpty(currentUserCart.getItems())) {
            Set<CartItem> currentUserCartItems = currentUserCart.getItems();
            for (CartItem cartItem : currentUserCartItems) {
                if (cartItem.equals(item)) {
                    itemToRemove = cartItem;
                    break;
                }
            }
        }

        if (Objects.nonNull(itemToRemove)) {
            currentUserCart.getItems().remove(itemToRemove);
            CustomerCart save = cartRepo.save(currentUserCart);
            itemRepo.setOperationSettings(GWPagingAndSortingRepoSettings.HARD_DELETE_SETTINGS);
            itemRepo.delete(itemToRemove);
            itemRepo.setOperationSettings(GWPagingAndSortingRepoSettings.DEFAULT_SETTINGS);
            return save != null;
        }

        return true;
    }
}
