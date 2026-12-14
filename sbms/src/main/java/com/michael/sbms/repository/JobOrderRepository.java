package com.michael.sbms.repository;

import com.michael.sbms.model.JobOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface JobOrderRepository extends JpaRepository<JobOrder, Long> {

    List<JobOrder> findByDate(LocalDate date);

    List<JobOrder> findByDateBetween(LocalDate start, LocalDate end);

    @Query("select coalesce(sum(job.amount), 0.0) from JobOrder job where job.date = :date")
    Double sumAmountByDate(@Param("date") LocalDate date);

    @Query("select coalesce(sum(job.amount), 0) from JobOrder job where job.date between :start and :end")
    Double sumAmountBetweenDates(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("select coalesce(sum(job.amount), 0) from JobOrder job")
    Double sumAllAmounts();
}
