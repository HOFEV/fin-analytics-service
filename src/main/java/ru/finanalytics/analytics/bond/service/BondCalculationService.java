package ru.finanalytics.analytics.bond.service;

import org.springframework.stereotype.Service;
import ru.finanalytics.analytics.bond.dto.BondCalculationRequest;
import ru.finanalytics.analytics.bond.dto.BondCalculationResponse;
import ru.finanalytics.catalog.bond.entity.BondEntity;
import ru.finanalytics.catalog.bond.repository.BondRepository;
import ru.finanalytics.common.exception.BusinessRuleException;
import ru.finanalytics.common.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
public class BondCalculationService {

    private static final BigDecimal ONE_HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal TWELVE = BigDecimal.valueOf(12);

    private final BondRepository bondRepository;

    public BondCalculationService(BondRepository bondRepository) {
        this.bondRepository = bondRepository;
    }

    public BondCalculationResponse calculate(Long bondId, BondCalculationRequest request) {
        BondEntity bond = bondRepository.findById(bondId)
                .orElseThrow(() -> new ResourceNotFoundException("Bond with id=" + bondId + " not found"));

        BigDecimal currentPrice = bond.getCurrentPrice();
        BigDecimal nominalValue = bond.getNominalValue();
        BigDecimal couponPercent = bond.getCouponPercent();
        int lotSize = bond.getLotSize() != null && bond.getLotSize() > 0 ? bond.getLotSize() : 1;

        BigDecimal lotPrice = scaleMoney(currentPrice.multiply(BigDecimal.valueOf(lotSize)));

        long quantityLots = request.investmentAmount()
                .divide(lotPrice, 0, RoundingMode.DOWN)
                .longValue();

        if (quantityLots < 1) {
            throw new BusinessRuleException(
                    "Investment amount is less than the minimum purchasable lot value: " + lotPrice
            );
        }

        long quantityBonds = quantityLots * lotSize;

        BigDecimal usedAmount = scaleMoney(lotPrice.multiply(BigDecimal.valueOf(quantityLots)));
        BigDecimal unusedAmount = scaleMoney(request.investmentAmount().subtract(usedAmount));

        BigDecimal annualCouponIncomePerBond = nominalValue
                .multiply(couponPercent)
                .divide(ONE_HUNDRED, 8, RoundingMode.HALF_UP);

        BigDecimal couponIncomeForTerm = annualCouponIncomePerBond
                .multiply(BigDecimal.valueOf(quantityBonds))
                .multiply(BigDecimal.valueOf(request.termMonths()))
                .divide(TWELVE, 8, RoundingMode.HALF_UP);

        boolean redemptionHappens = bond.getMaturityDate() != null
                && !bond.getMaturityDate().isAfter(LocalDate.now().plusMonths(request.termMonths()));

        BigDecimal redemptionIncome = BigDecimal.ZERO;
        if (redemptionHappens) {
            redemptionIncome = nominalValue
                    .subtract(currentPrice)
                    .multiply(BigDecimal.valueOf(quantityBonds));
        }

        BigDecimal grossIncome = couponIncomeForTerm.add(redemptionIncome);
        BigDecimal commissionAmount = usedAmount
                .multiply(request.brokerCommissionPercent())
                .divide(ONE_HUNDRED, 8, RoundingMode.HALF_UP);

        BigDecimal taxAmount = grossIncome
                .multiply(request.taxPercent())
                .divide(ONE_HUNDRED, 8, RoundingMode.HALF_UP);

        BigDecimal netIncome = grossIncome
                .subtract(commissionAmount)
                .subtract(taxAmount);

        BigDecimal finalAmount = scaleMoney(request.investmentAmount().add(netIncome));

        BigDecimal annualizedReturnPercent = netIncome
                .divide(usedAmount, 8, RoundingMode.HALF_UP)
                .multiply(TWELVE)
                .divide(BigDecimal.valueOf(request.termMonths()), 8, RoundingMode.HALF_UP)
                .multiply(ONE_HUNDRED);

        return new BondCalculationResponse(
                bond.getId(),
                bond.getName(),
                scaleMoney(currentPrice),
                lotSize,
                lotPrice,
                quantityLots,
                quantityBonds,
                scaleMoney(usedAmount),
                scaleMoney(unusedAmount),
                scaleMoney(grossIncome),
                scaleMoney(commissionAmount),
                scaleMoney(taxAmount),
                scaleMoney(netIncome),
                finalAmount,
                scalePercent(annualizedReturnPercent),
                buildExplanation(request.termMonths(), redemptionHappens)
        );
    }

    private String buildExplanation(Integer termMonths, boolean redemptionHappens) {
        StringBuilder sb = new StringBuilder();
        sb.append("Расчет выполнен по упрощенной модели на срок ")
                .append(termMonths)
                .append(" мес. ");

        sb.append("Учтены купонный доход, комиссия и налог. ");

        if (redemptionHappens) {
            sb.append("Так как срок перекрывает дату погашения, учтена разница между номиналом и текущей ценой. ");
        } else {
            sb.append("Так как срок не перекрывает дату погашения, доход от погашения не учитывался. ");
        }

        sb.append("НКД, точный график купонов и биржевая цена продажи до погашения в данной версии не учитываются.");

        return sb.toString();
    }

    private BigDecimal scaleMoney(BigDecimal value) {
        return value.setScale(4, RoundingMode.HALF_UP);
    }

    private BigDecimal scalePercent(BigDecimal value) {
        return value.setScale(4, RoundingMode.HALF_UP);
    }
}