package com.example.electricitybillapp.data;

import androidx.room.*;
import java.util.List;

@Dao
public interface BillDao {
    @Query("SELECT * FROM bills ORDER BY id DESC")
    List<BillEntity> getAllBills();

    @Insert
    void insertBill(BillEntity bill);

    @Update
    void updateBill(BillEntity bill);

    @Delete
    void deleteBill(BillEntity bill);

    @Query("SELECT * FROM bills WHERE id = :id")
    BillEntity getBillById(int id);
}