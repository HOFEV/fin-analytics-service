package ru.finanalytics.marketdata.rating.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.finanalytics.catalog.bond.entity.BondCreditRatingEntity;
import ru.finanalytics.catalog.bond.entity.BondEntity;
import ru.finanalytics.catalog.bond.repository.BondCreditRatingRepository;
import ru.finanalytics.catalog.bond.repository.BondRepository;
import ru.finanalytics.marketdata.rating.model.RawBondRatingResult;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BondRatingService {

    private static final Logger log = LoggerFactory.getLogger(BondRatingService.class);

    private final BondRepository bondRepository;
    private final BondCreditRatingRepository bondCreditRatingRepository;
    private final RatingProvider ratingProvider;
    private final RatingNormalizeService ratingNormalizeService;

    public BondRatingService(
            BondRepository bondRepository,
            BondCreditRatingRepository bondCreditRatingRepository,
            RatingProvider ratingProvider,
            RatingNormalizeService ratingNormalizeService
    ) {
        this.bondRepository = bondRepository;
        this.bondCreditRatingRepository = bondCreditRatingRepository;
        this.ratingProvider = ratingProvider;
        this.ratingNormalizeService = ratingNormalizeService;
    }

    public int refreshIssueRatings() {
        List<BondEntity> bonds = bondRepository.findAll();
        int updatedCount = 0;

        for (BondEntity bond : bonds) {
            String isin = bond.getIsin();

            if (isin == null || isin.isBlank()) {
                continue;
            }

            if (!shouldRefresh(isin)) {
                continue;
            }

            try {
                Optional<RawBondRatingResult> result = ratingProvider.findIssueRatingByIsin(isin);

                if (result.isPresent()) {
                    upsertRating(bond, result.get());
                    updatedCount++;
                    log.info("Rating updated for ISIN={}", isin);
                } else {
                    markCheckedWithoutRating(bond);
                    log.info("Rating not found for ISIN={}", isin);
                }
            } catch (RuntimeException ex) {
                log.warn("Rating refresh failed for ISIN={}: {}", isin, ex.getMessage());
            }
        }

        return updatedCount;
    }

    private boolean shouldRefresh(String isin) {
        return bondCreditRatingRepository.findByIsin(isin)
                .map(existing -> existing.getCheckedAt() == null
                        || existing.getCheckedAt().isBefore(LocalDateTime.now().minusHours(24)))
                .orElse(true);
    }

    private void upsertRating(BondEntity bond, RawBondRatingResult raw) {
        BondCreditRatingEntity entity = bondCreditRatingRepository.findByIsin(bond.getIsin())
                .orElseGet(BondCreditRatingEntity::new);

        entity.setIsin(bond.getIsin());
        entity.setSecid(bond.getTicker());
        entity.setRatingValueRaw(raw.ratingValueRaw());
        entity.setRatingValueNormalized(ratingNormalizeService.normalize(raw.ratingValueRaw()));
        entity.setRatingAgency(raw.ratingAgency());
        entity.setRatingScale(raw.ratingScale());
        entity.setRatingObjectType(raw.ratingObjectType());
        entity.setRatingAction(raw.ratingAction());
        entity.setRatingStatus(raw.ratingStatus());
        entity.setIsActive(ratingNormalizeService.isActive(raw.ratingStatus(), raw.ratingAction()));
        entity.setRatingDate(raw.ratingDate());
        entity.setSourceName(ratingProvider.getProviderName());
        entity.setSourceUrl(raw.sourceUrl());
        entity.setCheckedAt(LocalDateTime.now());

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }
        entity.setUpdatedAt(LocalDateTime.now());

        bondCreditRatingRepository.save(entity);
    }

    private void markCheckedWithoutRating(BondEntity bond) {
        BondCreditRatingEntity entity = bondCreditRatingRepository.findByIsin(bond.getIsin())
                .orElseGet(BondCreditRatingEntity::new);

        entity.setIsin(bond.getIsin());
        entity.setSecid(bond.getTicker());
        entity.setRatingValueRaw(null);
        entity.setRatingValueNormalized(null);
        entity.setRatingAgency(null);
        entity.setRatingScale(null);
        entity.setRatingObjectType(null);
        entity.setRatingAction(null);
        entity.setRatingStatus(null);
        entity.setIsActive(false);
        entity.setRatingDate(null);
        entity.setSourceName(ratingProvider.getProviderName());
        entity.setSourceUrl(null);
        entity.setCheckedAt(LocalDateTime.now());

        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(LocalDateTime.now());
        }
        entity.setUpdatedAt(LocalDateTime.now());

        bondCreditRatingRepository.save(entity);
    }
}