package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.DraftPayment;
import com.example.Web_Based.Advertising.Agency.model.DraftPaymentStatus;
import com.example.Web_Based.Advertising.Agency.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DraftPaymentRepository extends JpaRepository<DraftPayment, Long> {
    
    List<DraftPayment> findByUser(User user);
    
    List<DraftPayment> findByAdvertisement(Advertisement advertisement);
    
    List<DraftPayment> findByStatus(DraftPaymentStatus status);
    
    @Query("SELECT dp FROM DraftPayment dp WHERE dp.user = :user ORDER BY dp.createdAt DESC")
    List<DraftPayment> findByUserOrderByCreatedAtDesc(@Param("user") User user);
    
    @Query("SELECT dp FROM DraftPayment dp WHERE dp.advertisement = :advertisement ORDER BY dp.createdAt DESC")
    List<DraftPayment> findByAdvertisementOrderByCreatedAtDesc(@Param("advertisement") Advertisement advertisement);
}
