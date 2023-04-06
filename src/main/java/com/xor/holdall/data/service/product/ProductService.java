package com.xor.holdall.data.service.product;

import com.xor.groundwork.domain.model.entities.ApprovalStatus;
import com.xor.groundwork.springboot.data.service.AbstractEntityFilterableCrudService;
import com.xor.holdall.data.model.product.Product;
import com.xor.holdall.data.model.product.ProductGroup;
import com.xor.holdall.data.model.product.masters.ProductCategory;
import com.xor.holdall.data.model.product.stocklog.StockLogEntry;
import com.xor.holdall.data.model.salesorder.SalesOrder;
import com.xor.holdall.data.model.salesorder.SalesOrderStatus;
import com.xor.holdall.data.repository.product.ProductGroupRepository;
import com.xor.holdall.data.repository.product.ProductRepository;
import com.xor.holdall.data.repository.product.master.ProductCategoryRepository;
import com.xor.holdall.utils.AppConstants;
import com.xor.holdall.utils.UIInfoMessages;
import com.xor.vaadinstarter.utils.SecurityUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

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
            Double updatedCommited = findById.get().getCommitedStock() + quantity;

            var logEntry = createEntry(orderNo, quantity, status, "commitStock");

            logEntry.setAvailableStock(product.getAvailableStock());
            logEntry.setCommitedStock(product.getCommitedStock());
            logEntry.setSoldStock(product.getSoldTill());
            logEntry.setUpdatedAvailableQuantity(updatedStock);
            logEntry.setUpdatedCommitedQuantity(updatedCommited);
            logEntry.setUpdatedSoldQuantity(product.getSoldTill());

            if (Objects.isNull(product.getStockLog())) {
                product.setStockLog(new ArrayList<>());
            }

            product.getStockLog().add(logEntry);

            product.setAvailableStock(updatedStock);
            product.setCommitedStock(updatedCommited);
            this.save(product);
        }
    }

    synchronized public void decrementStock(Long productId, Double quantity, String orderNo, SalesOrderStatus status) {
        Optional<Product> findById = this.findById(productId);
        if (findById.isPresent()) {
            Product product = findById.get();
            Double updatedCommited = findById.get().getCommitedStock() - quantity;
            Double updatedTotalSold = findById.get().getSoldTill() + quantity;

            var logEntry = createEntry(orderNo, quantity, status, "decrementStock");

            logEntry.setAvailableStock(product.getAvailableStock());
            logEntry.setCommitedStock(product.getCommitedStock());
            logEntry.setSoldStock(product.getSoldTill());
            logEntry.setUpdatedAvailableQuantity(product.getAvailableStock());
            logEntry.setUpdatedCommitedQuantity(updatedCommited);
            logEntry.setUpdatedSoldQuantity(updatedTotalSold);

            if (Objects.isNull(product.getStockLog())) {
                product.setStockLog(new ArrayList<>());
            }

            product.getStockLog().add(logEntry);

            product.setCommitedStock(updatedCommited);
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
            Double updatedCommited = findById.get().getCommitedStock() - quantity;

            var logEntry = createEntry(orderNo, quantity, status, "incrementForRevert");

            logEntry.setAvailableStock(product.getAvailableStock());
            logEntry.setCommitedStock(product.getCommitedStock());
            logEntry.setSoldStock(product.getSoldTill());
            logEntry.setUpdatedAvailableQuantity(updatedStock);
            logEntry.setUpdatedCommitedQuantity(updatedCommited);
            logEntry.setUpdatedSoldQuantity(product.getSoldTill());

            if (Objects.isNull(product.getStockLog())) {
                product.setStockLog(new ArrayList<>());
            }

            product.getStockLog().add(logEntry);

            product.setAvailableStock(updatedStock);
            product.setCommitedStock(updatedCommited);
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

            var logEntry = createEntry(orderNo, quantity, status, "incrementForRefund");

            logEntry.setAvailableStock(product.getAvailableStock());
            logEntry.setCommitedStock(product.getCommitedStock());
            logEntry.setSoldStock(product.getSoldTill());
            logEntry.setUpdatedAvailableQuantity(updatedStock);
            logEntry.setUpdatedCommitedQuantity(product.getCommitedStock());
            logEntry.setUpdatedSoldQuantity(updatedTotalSold);

            if (Objects.isNull(product.getStockLog())) {
                product.setStockLog(new ArrayList<>());
            }

            product.getStockLog().add(logEntry);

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

            var logEntry = createEntry(orderNo, quantity, status, "incrementForExchange");

            logEntry.setAvailableStock(product.getAvailableStock());
            logEntry.setCommitedStock(product.getCommitedStock());
            logEntry.setSoldStock(product.getSoldTill());
            logEntry.setUpdatedAvailableQuantity(updatedStock);
            logEntry.setUpdatedCommitedQuantity(product.getCommitedStock());
            logEntry.setUpdatedSoldQuantity(updatedTotalSold);

            if (Objects.isNull(product.getStockLog())) {
                product.setStockLog(new ArrayList<>());
            }

            product.getStockLog().add(logEntry);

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

    private StockLogEntry createEntry(String orderNo, Double quantity, SalesOrderStatus status, String methodName) {
        StockLogEntry logEntry = new StockLogEntry();
        logEntry.setOrderNo(orderNo);
        logEntry.setLogDate(LocalDateTime.now());

        if (SecurityUtils.isUserLoggedIn()) {
            logEntry.setByUser(SecurityUtils.getUsername());
        } else {
            logEntry.setByUser(UIInfoMessages.ORDER_LOG_AUTO_NAME);
        }
        logEntry.setOrderQuantity(quantity);
        logEntry.setOrderStatus(status.getDisplayName());
        logEntry.setMethodName(methodName);

        return logEntry;
    }
}
