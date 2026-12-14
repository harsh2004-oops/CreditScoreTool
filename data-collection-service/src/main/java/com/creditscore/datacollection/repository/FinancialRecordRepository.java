package com.creditscore.datacollection.repository;

import com.creditscore.datacollection.entity.FinancialRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, Long> { }
