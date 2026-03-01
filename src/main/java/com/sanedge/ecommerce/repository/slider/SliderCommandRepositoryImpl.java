package com.sanedge.ecommerce.repository.slider;

import com.sanedge.ecommerce.models.Slider;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public class SliderCommandRepositoryImpl implements SliderCommandRepositoryCustom {

    private final DatabaseClient db;

    public SliderCommandRepositoryImpl(DatabaseClient db) {
        this.db = db;
    }
    
    @Override
    public Mono<Slider> trashed(Long sliderId) {
        return db.sql("""
                UPDATE sliders
                SET deleted_at = CURRENT_TIMESTAMP
                WHERE slider_id = :sliderId AND deleted_at IS NULL
                RETURNING *
                """)
                .bind("sliderId", sliderId)
                .map((row, meta) -> {
                    Slider s = new Slider();
                    s.setSliderId(row.get("slider_id", Long.class));
                    s.setName(row.get("name", String.class));
                    s.setImage(row.get("image_url", String.class));
                    s.setDeletedAt(row.get("deleted_at", java.time.LocalDateTime.class));
                    return s;
                })
                .one();
    }

    @Override
    public Mono<Slider> restore(Long sliderId) {
        return db.sql("""
                UPDATE sliders
                SET deleted_at = NULL
                WHERE slider_id = :sliderId AND deleted_at IS NOT NULL
                RETURNING *
                """)
                .bind("sliderId", sliderId)
                .map((row, meta) -> {
                    Slider s = new Slider();
                    s.setSliderId(row.get("slider_id", Long.class));
                    s.setName(row.get("name", String.class));
                    s.setImage(row.get("image_url", String.class));
                    s.setDeletedAt(row.get("deleted_at", java.time.LocalDateTime.class));
                    return s;
                })
                .one();
    }

    @Override
    public Mono<Boolean> deletePermanent(Long sliderId) {
        return db.sql("""
                DELETE FROM sliders
                WHERE slider_id = :sliderId AND deleted_at IS NOT NULL
                """)
                .bind("sliderId", sliderId)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }

    @Override
    public Mono<Boolean> restoreAllDeleted() {
        return db.sql("""
                UPDATE sliders
                SET deleted_at = NULL
                WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }

    @Override
    public Mono<Boolean> deleteAllDeleted() {
        return db.sql("""
                DELETE FROM sliders
                WHERE deleted_at IS NOT NULL
                """)
                .fetch()
                .rowsUpdated()
                .map(count -> count > 0);
    }
}