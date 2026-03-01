package com.sanedge.ecommerce.repository.merchantdetail;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sanedge.ecommerce.models.merchant.MerchantDetailsRelation;
import com.sanedge.ecommerce.models.merchant.MerchantSocialMediaLink;

import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class MerchantDetailQueryRepositoryImpl implements MerchantDetailQueryRepositoryCustom {

    private final DatabaseClient databaseClient;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    @Transactional(readOnly = true)
    public Flux<MerchantDetailsRelation> findAllWithSocialLinks(String keyword, Integer limit, Integer offset) {
        return queryWithSocialLinks(keyword, null, null, limit, offset);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<MerchantDetailsRelation> findActiveWithSocialLinks(String keyword, Integer limit, Integer offset) {
        return queryWithSocialLinks(keyword, true, null, limit, offset);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<MerchantDetailsRelation> findTrashedWithSocialLinks(String keyword, Integer limit, Integer offset) {
        return queryWithSocialLinks(keyword, false, null, limit, offset);
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<MerchantDetailsRelation> findByIdWithSocialLinks(Long merchantDetailId) {
        return queryWithSocialLinks(null, null, merchantDetailId, null, null)
                .next(); 
    }

    @Override
    public Mono<Long> countAllWithSocialLinks(String keyword) {
        return countQuery(keyword, null);
    }

    @Override
    public Mono<Long> countActiveWithSocialLinks(String keyword) {
        return countQuery(keyword, true);
    }

    @Override
    public Mono<Long> countTrashedWithSocialLinks(String keyword) {
        return countQuery(keyword, false);
    }


    private Flux<MerchantDetailsRelation> queryWithSocialLinks(String keyword, Boolean isActive, Long id, Integer limit, Integer offset) {
        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT " +
                "md.merchant_detail_id, md.merchant_id, md.display_name, md.cover_image_url, md.logo_url, " +
                "md.short_description, md.website_url, md.created_at, md.updated_at, md.deleted_at, " +
                "m.name AS merchant_name, " +
                "json_agg(json_build_object('id', sml.merchant_social_id, 'platform', sml.platform, 'url', sml.url)) AS social_media_links " +
                "FROM merchant_details md " +
                "JOIN merchants m ON md.merchant_id = m.merchant_id " +
                "LEFT JOIN merchant_social_media_links sml ON sml.merchant_detail_id = md.merchant_detail_id " +
                "WHERE 1=1 ");

        if (keyword != null) {
            sqlBuilder.append("AND LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')) ");
        }
        if (isActive != null) {
            if (isActive) {
                sqlBuilder.append("AND m.deleted_at IS NULL ");
            } else {
                sqlBuilder.append("AND m.deleted_at IS NOT NULL ");
            }
        }
        if (id != null) {
            sqlBuilder.append("AND md.merchant_detail_id = :id ");
        }

        sqlBuilder.append("GROUP BY md.merchant_detail_id, m.merchant_id ORDER BY md.created_at DESC ");

        if (limit != null && offset != null) {
            sqlBuilder.append("LIMIT :limit OFFSET :offset");
        }

        DatabaseClient.GenericExecuteSpec spec = databaseClient.sql(sqlBuilder.toString());

        if (keyword != null) spec = spec.bind("keyword", keyword);
        if (id != null) spec = spec.bind("id", id);
        if (limit != null && offset != null) {
            spec = spec.bind("limit", limit).bind("offset", offset);
        }

        return spec.map((row, metadata) -> mapRow(row, metadata)).all();
    }

    private Mono<Long> countQuery(String keyword, Boolean isActive) {
        StringBuilder sqlBuilder = new StringBuilder(
                "SELECT COUNT(DISTINCT md.merchant_detail_id) " +
                "FROM merchant_details md " +
                "JOIN merchants m ON md.merchant_id = m.merchant_id " +
                "WHERE 1=1 ");

        if (keyword != null) {
            sqlBuilder.append("AND LOWER(m.name) LIKE LOWER(CONCAT('%', :keyword, '%')) ");
        }
        if (isActive != null) {
            if (isActive) {
                sqlBuilder.append("AND m.deleted_at IS NULL ");
            } else {
                sqlBuilder.append("AND m.deleted_at IS NOT NULL ");
            }
        }

        DatabaseClient.GenericExecuteSpec spec = databaseClient.sql(sqlBuilder.toString());

        if (keyword != null) spec = spec.bind("keyword", keyword);

        return spec.map(row -> row.get(0, Long.class)).one();
    }

    private MerchantDetailsRelation mapRow(Row row, RowMetadata rowMetadata) {
        MerchantDetailsRelation dto = new MerchantDetailsRelation();
        dto.setId(row.get("merchant_detail_id", Integer.class));
        dto.setMerchantId(row.get("merchant_id", Integer.class));
        dto.setDisplayName(row.get("display_name", String.class));
        dto.setCoverImageUrl(row.get("cover_image_url", String.class));
        dto.setLogoUrl(row.get("logo_url", String.class));
        dto.setShortDescription(row.get("short_description", String.class));
        dto.setWebsiteUrl(row.get("website_url", String.class));

        if (row.get("created_at") != null)
            dto.setCreatedAt(row.get("created_at").toString());
        if (row.get("updated_at") != null)
            dto.setUpdatedAt(row.get("updated_at").toString());
        if (row.get("deleted_at") != null)
            dto.setDeletedAt(row.get("deleted_at").toString());

        String jsonLinks = row.get("social_media_links", String.class);
        if (jsonLinks != null && !jsonLinks.equals("[]") && !jsonLinks.equals("[null]")) {
            try {
                List<MerchantSocialMediaLink> links = Arrays.asList(
                        mapper.readValue(jsonLinks, MerchantSocialMediaLink[].class));
                dto.setSocialMediaLinks(links);
            } catch (JsonProcessingException e) {
                dto.setSocialMediaLinks(Collections.emptyList());
            }
        } else {
            dto.setSocialMediaLinks(Collections.emptyList());
        }

        return dto;
    }
}