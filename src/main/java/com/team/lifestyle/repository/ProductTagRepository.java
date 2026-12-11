package com.team.lifestyle.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.team.lifestyle.entity.ProductTagEntity;
import com.team.lifestyle.enums.ProductSaleStatus;

public interface ProductTagRepository extends JpaRepository<ProductTagEntity, Long> {

    List<ProductTagEntity> findByProductId(Long productId);

    // 태그별 연결된 상품 수 (삭제된 상품 제외). 관리자 태그 목록의 "상품 N개"
    @Query("select pt.tagId as tagId, count(pt) as productCount from ProductTagEntity pt, ProductEntity p "
            + "where p.productId = pt.productId and p.saleStatus <> :deleted group by pt.tagId")
    List<TagUsage> countProductsByTag(@Param("deleted") ProductSaleStatus deleted);

    // 한 태그에 연결된 상품 수 (삭제된 상품 제외). 태그 수정 때 "영향받은 상품 수"
    @Query("select count(pt) from ProductTagEntity pt, ProductEntity p "
            + "where p.productId = pt.productId and pt.tagId = :tagId and p.saleStatus <> :deleted")
    long countProducts(@Param("tagId") Long tagId, @Param("deleted") ProductSaleStatus deleted);

    interface TagUsage {
        Long getTagId();

        Long getProductCount();
    }
}
