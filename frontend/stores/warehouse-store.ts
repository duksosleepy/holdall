import {makeAutoObservable} from 'mobx';

export class WarehouseStore {
    warehouseId: number = -1;
    private WAREHOUSE_KEY = 'WAREHOUSE_KEY';

    constructor() {
        makeAutoObservable(this);
        this.warehouseId = this.getLocalStorageWarehouseId();
    }

    setWarehouse(id: number) {
        this.warehouseId = id;
        this.updateLocalStorageWarehouse(this.warehouseId);
        window.location.reload();
    }

    updateLocalStorageWarehouse(warehouseId: number): void {
        localStorage.setItem(this.WAREHOUSE_KEY, JSON.stringify(this.warehouseId));
    }

    getLocalStorageWarehouseId(): number {
        if (!localStorage.getItem(this.WAREHOUSE_KEY)) {
            if (this.warehouseId && this.warehouseId > 0) {
                localStorage.setItem(this.WAREHOUSE_KEY, JSON.stringify(this.warehouseId));
            } else {
                if (!this.warehouseId) {
                    return -1;
                }
            }
        }

        let localWarehouseId: number = JSON.parse(localStorage.getItem(this.WAREHOUSE_KEY)!);
        if (!localWarehouseId) {
            return -1;
        }

        return localWarehouseId;
    }
}

export const warehouseStore = new WarehouseStore();