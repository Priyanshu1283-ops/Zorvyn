package com.zorvyn.project.repository;

import com.zorvyn.project.entity.Transaction;
import com.zorvyn.project.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long>,
        JpaSpecificationExecutor<Transaction> {

    @Query("SELECT COALESCE(SUM(t.amount), CAST(0 AS java.math.BigDecimal)) FROM Transaction t WHERE t.type = :type AND t.date BETWEEN :from AND :to AND t.deletedAt IS NULL")
    BigDecimal sumByTypeAndDateRange(@Param("type") TransactionType type,
                                    @Param("from") LocalDate from,
                                    @Param("to") LocalDate to);

    @Query("""
            SELECT t.category, COALESCE(SUM(t.amount), CAST(0 AS java.math.BigDecimal))
            FROM Transaction t
            WHERE t.date BETWEEN :from AND :to AND t.deletedAt IS NULL
            GROUP BY t.category
            """)
    List<Object[]> sumByCategoryAndDateRange(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = """
            SELECT TO_CHAR(t.date, 'YYYY-MM') as month, t.type, COALESCE(SUM(t.amount), 0)
            FROM transactions t
            WHERE t.deleted_at IS NULL
              AND t.date BETWEEN :from AND :to
            GROUP BY TO_CHAR(t.date, 'YYYY-MM'), t.type
            ORDER BY TO_CHAR(t.date, 'YYYY-MM')
            """, nativeQuery = true)
    List<Object[]> monthlyTrends(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query(value = """
            SELECT * FROM transactions t
            WHERE t.deleted_at IS NULL
              AND t.date BETWEEN :from AND :to
            ORDER BY t.created_at DESC
            LIMIT 5
            """, nativeQuery = true)
    List<Transaction> findTop5ByDateRangeOrderByCreatedAtDesc(@Param("from") LocalDate from, @Param("to") LocalDate to);
}
