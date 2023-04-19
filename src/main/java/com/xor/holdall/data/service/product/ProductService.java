package com.xor.holdall.data.service.product;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.utils.AppConstants;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class ProductService extends AbstractEntityFilterableCrudService<Product, String> {

    private final ProductRepository _repo;
    private final ProductGroupRepository groupRepo;
    private final ProductCategoryRepository catRepo;
    private ProductCategory uncategorized;

    public ProductService(ProductRepository repo, ProductCategoryRepository catRepo, ProductGroupRepository groupRepo) {
        super(repo);
        this.groupRepo = groupRepo;
        this._repo = repo;
        this.catRepo = catRepo;
        addBeforeSaveNewCallback(this::beforeSaveNew);
    }

    private void beforeSaveNew(Product save) {
        if (CollectionUtils.isEmpty(save.getProductCategory())) {
            uncategorized = getUncategorized();
            HashSet<ProductCategory> cats = new HashSet<>();
            cats.add(uncategorized);
            save.setProductCategory(cats);
        }
    }

    public ProductCategory getUncategorized() {
        ProductCategory category = catRepo.findByCategory(AppConstants.UNCATEGORIZED_CAT_NAME);
        if (category == null) {
            category = new ProductCategory();
            category.setCategory(AppConstants.UNCATEGORIZED_CAT_NAME);
            category.setShowInMenu(false);
            category.setFeatured(false);
            return catRepo.save(category);
        }

        return category;
    }

    synchronized public void orderPlaced(SalesOrder order) {
        order.getItems().forEach(item -> {
            this.commitStock(Objects.isNull(item.getVariation()) ? item.getProduct().getId()
                    : item.getVariation().getId(), item.getQuantity(), order.getOrderNo(), order.getOrderStatus());
        });
    }

    synchronized public void orderPaymentSuccess(SalesOrder order) {
        order.getItems().forEach(item -> {
            this.decrementStock(Objects.isNull(item.getVariation()) ? item.getProduct().getId()
                    : item.getVariation().getId(), item.getQuantity(), order.getOrderNo(), order.getOrderStatus());
        });
    }

    synchronized public void orderRefunded(SalesOrder order) {
        order.getItems().forEach(item -> {
            this.incrementForRefund(Objects.isNull(item.getVariation()) ? item.getProduct().getId()
                            : item.getVariation().getId(), item.getNewRefundedQuantity(), order.getOrderNo(),
                    order.getOrderStatus());
        });
    }

    synchronized public void orderReverted(SalesOrder order) {
        order.getItems().forEach(item -> {
            this.incrementForRevert(Objects.isNull(item.getVariation()) ? item.getProduct().getId()
                    : item.getVariation().getId(), item.getQuantity(), order.getOrderNo(), order.getOrderStatus());
        });
    }

    synchronized public void orderCancelledFromProcessing(SalesOrder order) {
        order.getItems().forEach(item -> {
            this.incrementForRefund(Objects.isNull(item.getVariation()) ? item.getProduct().getId()
                    : item.getVariation().getId(), item.getQuantity(), order.getOrderNo(), order.getOrderStatus());
        });
    }

    synchronized public void commitStock(Long productId, Double quantity, String orderNo, SalesOrderStatus status) {
        Optional<Product> findById = this.findById(productId);
        if (findById.isPresent()) {
            Product product = findById.get();
            Double updatedStock = findById.get().getAvailableStock() - quantity;
            Double updatedCommitted = findById.get().getCommittedStock() + quantity;
            product.setAvailableStock(updatedStock);
            product.setCommittedStock(updatedCommitted);
            this.save(product);
        }
    }

    synchronized public void decrementStock(Long productId, Double quantity, String orderNo, SalesOrderStatus status) {
        Optional<Product> findById = this.findById(productId);
        if (findById.isPresent()) {
            Product product = findById.get();
            Double updatedCommitted = findById.get().getCommittedStock() - quantity;
            Double updatedTotalSold = findById.get().getSoldTill() + quantity;
            product.setCommittedStock(updatedCommitted);
            product.setSoldTill(updatedTotalSold);
            this.save(product);
        }
    }

    synchronized public void incrementForRevert(Long productId, Double quantity, String orderNo,
                                                SalesOrderStatus status) {
        Optional<Product> findById = this.findById(productId);
        if (findById.isPresent()) {
            Product product = findById.get();
            Double updatedStock = findById.get().getAvailableStock() + quantity;
            Double updatedCommitted = findById.get().getCommittedStock() - quantity;
            product.setAvailableStock(updatedStock);
            product.setCommittedStock(updatedCommitted);
            this.save(product);
        }
    }

    synchronized public void incrementForRefund(Long productId, Double quantity, String orderNo,
                                                SalesOrderStatus status) {
        Optional<Product> findById = this.findById(productId);
        if (findById.isPresent()) {
            Product product = findById.get();
            Double updatedStock = findById.get().getAvailableStock() + quantity;
            Double updatedTotalSold = findById.get().getSoldTill() - quantity;
            product.setAvailableStock(updatedStock);
            product.setSoldTill(updatedTotalSold);
            this.save(product);
        }
    }

    synchronized public void incrementForExchange(Long productId, Double quantity, String orderNo,
                                                  SalesOrderStatus status) {
        Optional<Product> findById = this.findById(productId);
        if (findById.isPresent()) {
            Product product = findById.get();
            Double updatedStock = findById.get().getAvailableStock() + quantity;
            Double updatedTotalSold = findById.get().getSoldTill() - quantity;
            product.setAvailableStock(updatedStock);
            product.setSoldTill(updatedTotalSold);
            this.save(product);
        }
    }

    synchronized public Product updateAvailableStock(Product product, Double quantity) {
        logInfo("Updating stock for " + product.getSku() + " current stock is " + product.getAvailableStock()
                + " updating to " + quantity);

        if (quantity.compareTo(product.getAvailableStock()) > 0) {
            product.setLastInventoryUpdate(LocalDateTime.now());

            ProductGroup foundGroup = groupRepo.findAllByVariations_id(product.getId());
            if (foundGroup != null) {
                foundGroup.setLastInventoryUpdate(LocalDateTime.now());
                groupRepo.save(foundGroup);
            }
        }

        if (quantity.compareTo(product.getAvailableStock()) != 0) {
            product.setAvailableStock(quantity);
            return this.save(product);
        }

        return product;
    }

    public List<Product> getTopSellingProducts(int limit) {
        return _repo.findTopSelling(ApprovalStatus.getActiveCompatibleStatus(), PageRequest.of(0, limit));
    }
}