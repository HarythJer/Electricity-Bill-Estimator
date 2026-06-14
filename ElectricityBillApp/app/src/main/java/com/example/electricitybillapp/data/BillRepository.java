package com.example.electricitybillapp.data;

import android.os.Handler;
import android.os.Looper;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BillRepository {
    private BillDao billDao;
    private ExecutorService executorService;
    private Handler mainHandler;

    public BillRepository(BillDao billDao) {
        this.billDao = billDao;
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public void insertBill(BillEntity bill, OnCompleteListener listener) {
        executorService.execute(() -> {
            billDao.insertBill(bill);
            if (listener != null) {
                mainHandler.post(listener::onComplete);
            }
        });
    }

    public void updateBill(BillEntity bill, OnCompleteListener listener) {
        executorService.execute(() -> {
            billDao.updateBill(bill);
            if (listener != null) {
                mainHandler.post(listener::onComplete);
            }
        });
    }

    public void deleteBill(BillEntity bill, OnCompleteListener listener) {
        executorService.execute(() -> {
            billDao.deleteBill(bill);
            if (listener != null) {
                mainHandler.post(listener::onComplete);
            }
        });
    }

    public void getBillById(int id, OnBillFetchedListener listener) {
        executorService.execute(() -> {
            BillEntity bill = billDao.getBillById(id);
            if (listener != null) {
                mainHandler.post(() -> listener.onBillFetched(bill));
            }
        });
    }

    public void getAllBills(OnBillsFetchedListener listener) {
        executorService.execute(() -> {
            List<BillEntity> bills = billDao.getAllBills();
            if (listener != null) {
                mainHandler.post(() -> listener.onBillsFetched(bills));
            }
        });
    }

    public interface OnCompleteListener {
        void onComplete();
    }

    public interface OnBillFetchedListener {
        void onBillFetched(BillEntity bill);
    }

    public interface OnBillsFetchedListener {
        void onBillsFetched(List<BillEntity> bills);
    }
}